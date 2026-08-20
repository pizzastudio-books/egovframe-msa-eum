package kr.go.waterbill.event;

import java.time.Duration;
import java.util.Collections;
import java.util.Properties;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import kr.go.waterbill.sys.RequestId;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 브로커에서 사건을 받아 처리기에 넘긴다. 19.3절.
 *
 * 상주 파드로 돈다. 웹 파드에 넣지 않은 이유는 둘다. 웹 파드는 부하에 따라
 * 늘고 줄어서(12.3절 HPA) 그때마다 파티션이 다시 나뉜다. 그리고 사건 처리가 밀리는
 * 것과 화면이 느려지는 것을 따로 봐야 한다.
 *
 * 처리한 뒤에 밀린 자리를 적는다. 적기 전에 죽으면 같은 사건을 다시 받는다.
 * 중복은 처리기가 사건 식별자로 거른다.
 */
public class EventConsumer implements Runnable {

    private static final Logger log = LoggerFactory.getLogger(EventConsumer.class);

    private final PaymentEventHandler handler;
    private final String servers;
    private final String topic;
    private final String groupId;
    private final ObjectMapper json = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private volatile boolean running = true;

    public EventConsumer(PaymentEventHandler handler, String servers, String topic,
                         String groupId) {
        this.handler = handler;
        this.servers = servers;
        this.topic = topic;
        this.groupId = groupId;
    }

    public void stop() {
        running = false;
    }

    /** 메시지 헤더에서 요청 식별자를 읽어 담는다. 없으면 사건 식별자로 대신한다. */
    private void putRequestId(ConsumerRecord<String, String> record) {
        org.apache.kafka.common.header.Header header =
                record.headers().lastHeader(RequestId.HEADER);
        if (header != null && header.value() != null && header.value().length > 0) {
            RequestId.put(new String(header.value(), java.nio.charset.Charset.forName("UTF-8")));
        } else {
            RequestId.put(RequestId.newId());
        }
    }

    public void run() {
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, servers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        // 처리가 끝난 뒤에 수동으로 적는다. 자동으로 적으면 처리 전에 적히는 일이 생긴다
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false");
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, "50");

        KafkaConsumer<String, String> consumer = new KafkaConsumer<String, String>(props);
        consumer.subscribe(Collections.singletonList(topic));
        log.info("사건을 받기 시작한다. 브로커={} 항목={} 모둠={}",
                new Object[] { servers, topic, groupId });

        try {
            while (running) {
                ConsumerRecords<String, String> records = consumer.poll(Duration.ofSeconds(2));
                int done = 0;
                int skipped = 0;
                for (ConsumerRecord<String, String> record : records) {
                    try {
                        // 보낸 쪽이 헤더에 실어 준 요청 식별자를 읽어 자기 로그에 단다.
                        // 브로커를 지나면 스레드가 끊기므로 여기서 다시 담아야 한다(20.3절)
                        putRequestId(record);
                        PaymentEvent event = json.readValue(record.value(), PaymentEvent.class);
                        if (handler.handle(event)) {
                            done++;
                        } else {
                            skipped++;
                        }
                    } catch (Exception e) {
                        // 이 사건 하나만 못 처리한다. 다음 사건으로 넘어간다.
                        // 못 처리한 건은 19.5절 점검 배치가 찾는다
                        log.error("사건을 못 처리했다. 파티션=" + record.partition()
                                + " 자리=" + record.offset(), e);
                    } finally {
                        RequestId.clear();
                    }
                }
                if (!records.isEmpty()) {
                    consumer.commitSync();
                    log.info("사건 처리. 받음={}건 처리={}건 버림={}건",
                            new Object[] { Integer.valueOf(records.count()),
                                    Integer.valueOf(done), Integer.valueOf(skipped) });
                }
            }
        } finally {
            consumer.close();
            log.info("사건 받기를 중단한다.");
        }
    }
}
