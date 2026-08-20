package kr.go.waterbill.batch;

import java.util.List;
import javax.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import kr.go.waterbill.billing.BillingService;

/**
 * 요금 산정 배치. 매월 25일 02시.
 *
 * 검침 마감 배치가 01시에 끝나 있어야 한다. 끝났는지는 tb_reading_plan.close_yn으로
 * 확인한다. 마감이 안 끝난 구역이 하나라도 있으면 이 배치는 로그만 남기고 넘어간다.
 *
 * 01시 배치가 늦게 끝나면 02시 배치가 실행되지 않아 해당 월의 요금이 산정되지 않는다.
 * 2019년 12월에 실제로 그랬다. 11장에서 다룬다.
 *
 * 산정은 부과 묶음의 BillingService가 한다. 구역 하나가 트랜잭션 하나다.
 */
@Component
public class BillingBatch {

    private static final Logger log = LoggerFactory.getLogger(BillingBatch.class);

    public static final String BATCH_ID = "BILLING";
    public static final String BATCH_NM = "요금 산정";

    @Resource
    private BillingService billingService;

    @Resource
    private BatchMapper batchMapper;

    @Resource
    private BatchLogService batchLogService;

    @Scheduled(cron = "0 0 2 25 * *")
    public void run() {
        execute(BatchDateUtil.currentYm(), "스케줄러");
    }

    public int execute(String billYm, String runBy) {
        int openCnt = batchMapper.selectOpenPlanCount(billYm);
        if (openCnt > 0) {
            batchLogService.skip(BATCH_ID, BATCH_NM, billYm, runBy,
                    "검침 마감이 안 끝난 구역이 " + openCnt + "개라 요금 산정을 하지 않았다.");
            return 0;
        }

        BatchLogVO batchLog = batchLogService.start(BATCH_ID, BATCH_NM, billYm, runBy);
        int calcCnt = 0;
        try {
            List<String> areaList = billingService.getClosedAreaList(billYm);
            for (int i = 0; i < areaList.size(); i++) {
                String areaCd = areaList.get(i);
                try {
                    calcCnt = calcCnt + billingService.calculateArea(billYm, areaCd, runBy);
                } catch (Exception e) {
                    // 구역 하나가 틀어져도 나머지는 산정한다. 예외는 로그로만 남긴다.
                    log.error("구역 요금 산정 실패 - " + billYm + " " + areaCd, e);
                }
            }
            batchLogService.success(batchLog, calcCnt);
        } catch (Exception e) {
            log.error("요금 산정 배치 실패 - " + billYm, e);
            batchLogService.fail(batchLog, e.getMessage());
        }
        return calcCnt;
    }
}
