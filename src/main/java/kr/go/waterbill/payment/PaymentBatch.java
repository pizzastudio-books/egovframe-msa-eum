package kr.go.waterbill.payment;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import javax.annotation.Resource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 자동이체 야간 배치.
 *
 * 웹과 같은 프로세스에서 돈다. 톰캣이 뜨면 스케줄러도 함께 돈다. 그래서 웹 서버를
 * 2대로 늘리면 같은 배치가 두 번 실행된다. 청구 파일이 2개 만들어지고 청구도
 * 두 번 나간다. 11장에서 이 배치를 웹에서 분리한다.
 */
@Component
public class PaymentBatch {

    private static final Logger log = LoggerFactory.getLogger(PaymentBatch.class);

    @Resource
    private AutoDebitService autoDebitService;

    /**
     * 매월 21일 새벽 2시. 청구 파일을 만들어 금융결제원에 보낸다.
     *
     * 납기가 매월 25일이라 나흘 전에 보낸다.
     */
    @Scheduled(cron = "0 0 2 21 * *")
    public void makeAndSendRequest() {
        String billYm = currentYm();
        log.info("자동이체 청구 배치 시작. 고지연월={}", billYm);

        long reqSeq = autoDebitService.makeRequestFile(billYm);
        if (reqSeq == 0L) {
            log.warn("자동이체 청구 파일을 만들지 못했다. 고지연월={}", billYm);
            return;
        }
        boolean sent = autoDebitService.sendRequest(reqSeq);
        log.info("자동이체 청구 배치 종료. 청구번호={} 전송={}",
                Long.valueOf(reqSeq), Boolean.valueOf(sent));
    }

    /**
     * 매월 23일 새벽 3시. 결과를 받아 수납으로 넣는다.
     *
     * 보낸 청구 중 결과를 아직 안 받은 것을 모두 처리한다.
     */
    @Scheduled(cron = "0 0 3 23 * *")
    public void receiveResult() {
        String billYm = currentYm();
        List<AutoDebitReqVO> list = autoDebitService.getRequestList(billYm);
        for (int i = 0; i < list.size(); i++) {
            AutoDebitReqVO req = list.get(i);
            if (!"Y".equals(req.getSendYn())) {
                continue;
            }
            autoDebitService.receiveResult(req.getReqSeq().longValue());
        }
        log.info("자동이체 결과 배치 종료. 고지연월={} 청구={}건",
                billYm, Integer.valueOf(list.size()));
    }

    private String currentYm() {
        return new SimpleDateFormat("yyyyMM").format(new Date());
    }
}
