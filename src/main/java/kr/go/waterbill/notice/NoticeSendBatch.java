package kr.go.waterbill.notice;

import java.text.SimpleDateFormat;
import java.util.Calendar;

import javax.annotation.Resource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 고지서 야간 배치.
 *
 * 웹과 같은 프로세스에서 돈다. 톰캣이 두 대면 두 대가 같은 시각에 같은 일을 한다.
 * 그래서 지금은 톰캣 한 대로만 운영한다. 11장에서 배치를 분리한다.
 */
@Component
public class NoticeSendBatch {

    private static final Logger log = LoggerFactory.getLogger(NoticeSendBatch.class);

    @Resource
    private NoticeService noticeService;

    /** 매월 5일 새벽 2시. 지난달 부과분의 고지서를 만든다. */
    @Scheduled(cron = "0 0 2 5 * *")
    public void makeMonthlyNotice() {
        String billYm = lastMonth();
        log.info("고지서 생성 배치를 시작합니다. 부과 연월 {}", billYm);
        try {
            int cnt = noticeService.makeNoticeAll(billYm);
            log.info("고지서 생성 배치를 마쳤습니다. {} 건", cnt);
        } catch (Exception e) {
            // 지저분한 곳 — 배치가 실패해도 로그만 남는다. 알림이 가지 않는다.
            log.error("고지서 생성 배치가 실패했습니다. 부과 연월 " + billYm, e);
        }
    }

    /** 매일 새벽 3시. 아직 안 나간 건을 다시 보낸다. */
    @Scheduled(cron = "0 0 3 * * *")
    public void sendPendingNotice() {
        String billYm = lastMonth();
        log.info("고지서 발송 배치를 시작합니다. 부과 연월 {}", billYm);
        try {
            int cnt = noticeService.sendAll(billYm);
            log.info("고지서 발송 배치를 마쳤습니다. {} 건", cnt);
        } catch (Exception e) {
            log.error("고지서 발송 배치가 실패했습니다. 부과 연월 " + billYm, e);
        }
    }

    private String lastMonth() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, -1);
        return new SimpleDateFormat("yyyyMM").format(cal.getTime());
    }
}
