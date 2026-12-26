package kr.go.waterbill.payment.outbox;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 보관함에 쌓인 사건을 브로커로 내보낸다. 19.3절.
 *
 * 주기가 짧아 크론잡 대신 상주로 둔다. 파드가 2개여도 잠금이 중복을 막는다
 * (OutboxStore.pickUnsent의 skip locked).
 *
 * 보내고 나서 보낸 시각을 적는 사이에 파드가 죽으면 같은 사건이 다시 나간다.
 * 이 구조가 보장하는 것은 최소 한 번 전달이다. 두 번째는 받는 쪽이 버린다.
 */
@Component
public class OutboxSender {

    private static final Logger log = LoggerFactory.getLogger(OutboxSender.class);

    private final OutboxStore store;
    private final KafkaTemplate<String, String> kafka;

    @Value("${waterbill.broker.topic:waterbill.payment}")
    private String topic;

    @Value("${waterbill.outbox.batch-size:100}")
    private int batchSize;

    /** 사람이 수동으로 정지시킬 수 있게 둔다. 19.3절 재현에서 쓴다. */
    @Value("${waterbill.outbox.enabled:true}")
    private boolean enabled;

    /**
     * 재시도 상한. 사건 종류마다 다르다.
     *
     * 수납 완료는 창구 직원이 화면에서 다시 저장할 수 있어 낮게 둔다. 수납 취소는
     * 안 되돌리면 고객 돈이 잘못 남으므로 높게 둔다.
     *
     * 회차가 아니라 시간으로 값을 잡는다. 2초에 한 번 도니까 30회면 1분, 120회면
     * 4분이다. 브로커 한 대를 다시 세우는 데 16초가 걸리므로(19.3절) 그보다 짧게
     * 두면 브로커가 돌아오기도 전에 전송을 포기한다.
     */
    @Value("${waterbill.outbox.max-try.done:30}")
    private int maxTryDone;

    @Value("${waterbill.outbox.max-try.canceled:120}")
    private int maxTryCanceled;

    public OutboxSender(OutboxStore store, KafkaTemplate<String, String> kafka) {
        this.store = store;
        this.kafka = kafka;
    }

    @Scheduled(fixedDelayString = "${waterbill.outbox.interval-ms:2000}")
    @Transactional
    public void send() {
        if (!enabled) {
            return;
        }
        List<Map<String, Object>> rows = store.pickUnsent(batchSize);
        if (rows.isEmpty()) {
            return;
        }
        int sent = 0;
        int gaveUp = 0;
        for (Map<String, Object> row : rows) {
            String eventId = (String) row.get("event_id");
            String bizKey = (String) row.get("biz_key");
            String eventType = (String) row.get("event_type");
            int tryCnt = ((Number) row.get("try_cnt")).intValue();
            int maxTry = "PAYMENT_CANCELED".equals(eventType) ? maxTryCanceled : maxTryDone;
            if (tryCnt >= maxTry) {
                store.giveUp(eventId, eventType, bizKey, tryCnt);
                gaveUp++;
                log.warn("재시도 상한을 넘었다. 사건={} 종류={} 시도={}회. 점검 목록에 올린다",
                        new Object[] { eventId, eventType, Integer.valueOf(tryCnt) });
                continue;
            }
            try {
                // 업무 키를 파티션 키로 준다. 같은 수용가의 같은 고지연월 사건은
                // 같은 파티션으로 가서 수납과 취소의 순서가 안 바뀐다.
                //
                // 요청 식별자는 메시지 헤더에 싣는다. 브로커를 지나면 요청 스레드가
                // 끊기므로 받는 쪽이 이 값을 읽어 자기 MDC에 담는다(20.3절)
                org.springframework.messaging.Message<String> message =
                        org.springframework.messaging.support.MessageBuilder
                                .withPayload((String) row.get("payload"))
                                .setHeader(org.springframework.kafka.support.KafkaHeaders.TOPIC, topic)
                                .setHeader(org.springframework.kafka.support.KafkaHeaders.KEY, bizKey)
                                .setHeader("X-Request-Id",
                                        row.get("req_id") == null ? "" : row.get("req_id"))
                                .build();
                kafka.send(message).get();
                store.markSent(eventId);
                sent++;
            } catch (Exception e) {
                store.markFailed(eventId, e.getMessage());
                log.warn("사건 전송 실패. 사건={} 업무키={} 사유={}",
                        new Object[] { eventId, bizKey, e.getMessage() });
            }
        }
        log.info("사건 전송. 대상={}건 성공={}건 손뗌={}건",
                new Object[] { Integer.valueOf(rows.size()), Integer.valueOf(sent),
                        Integer.valueOf(gaveUp) });
    }
}
