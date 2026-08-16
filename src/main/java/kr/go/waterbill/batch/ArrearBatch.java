package kr.go.waterbill.batch;

import javax.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import kr.go.waterbill.arrear.ArrearService;

/**
 * 미납 이월 배치. 매월 1일 04시.
 *
 * 납부 마감일이 지난 고지를 미납으로 넘기고 가산금을 더한다. 앞 달 고지서 발송이
 * 끝나 있어야 한다. 끝났는지는 tb_bill_notice.send_dt 로 확인한다. 발송을 시도조차
 * 안 한 건이 남아 있으면 로그만 남기고 넘어간다.
 *
 * 다른 3개는 25일에 돌지만 이 배치만 매월 1일에 돈다. 달을 넘겨서 앞 달 고지를 본다.
 *
 * 두 번 실행하면 가산금이 2번 더해진다. 막는 장치는 없다. 11장의 사고다.
 */
@Component
public class ArrearBatch {

    private static final Logger log = LoggerFactory.getLogger(ArrearBatch.class);

    public static final String BATCH_ID = "ARREAR";
    public static final String BATCH_NM = "미납 이월";

    @Resource
    private ArrearService arrearService;

    @Resource
    private BatchMapper batchMapper;

    @Resource
    private BatchLogService batchLogService;

    @Scheduled(cron = "0 0 4 1 * *")
    public void run() {
        execute(BatchDateUtil.currentYm(), "스케줄러");
    }

    /**
     * calcYm 은 가산금을 계산하는 달이다. 미납으로 넘길 고지는 그 앞 달 것이다.
     */
    public int execute(String calcYm, String runBy) {
        String prevYm = BatchDateUtil.addMonth(calcYm, -1);

        int notSentCnt = batchMapper.selectNoticeNotSentCount(prevYm);
        if (notSentCnt > 0) {
            batchLogService.skip(BATCH_ID, BATCH_NM, calcYm, runBy,
                    prevYm + " 고지서 발송이 안 끝난 건이 " + notSentCnt
                            + "건이라 미납 이월을 하지 않았다.");
            return 0;
        }

        BatchLogVO batchLog = batchLogService.start(BATCH_ID, BATCH_NM, calcYm, runBy);
        int procCnt = 0;
        try {
            log.info("마감일이 지난 미납 대상 {}건", Integer.valueOf(batchMapper.selectOverdueCount()));

            int arrearCnt = arrearService.makeArrear(prevYm);
            int interestCnt = arrearService.calcInterest(calcYm);
            log.info("미납 이월 {}건 가산금 {}건 - {}",
                    new Object[] { Integer.valueOf(arrearCnt), Integer.valueOf(interestCnt), calcYm });

            procCnt = arrearCnt;
            batchLogService.success(batchLog, procCnt);
        } catch (Exception e) {
            log.error("미납 이월 배치 실패 - " + calcYm, e);
            batchLogService.fail(batchLog, e.getMessage());
        }
        return procCnt;
    }
}
