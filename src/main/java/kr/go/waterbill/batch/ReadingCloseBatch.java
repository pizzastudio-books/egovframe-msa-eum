package kr.go.waterbill.batch;

import java.util.List;
import javax.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import kr.go.waterbill.reading.ReadingPlanVO;
import kr.go.waterbill.reading.ReadingService;

/**
 * 검침 마감 배치. 매월 25일 01시.
 *
 * 야간 배치 4개 중 앞이다. 이 배치가 구역을 마감해야 요금 산정 배치가 그 구역을
 * 대상으로 삼는다.
 *
 * 웹과 같은 프로세스에서 돈다. 톰캣이 요청을 받는 그 JVM 안에서 스케줄러가 실행되므로
 * 마감이 도는 동안 화면 응답이 느려진다. 11장에서 이 구조를 다룬다.
 *
 * 마감 처리 자체는 검침 묶음의 ReadingService 가 한다. 이 클래스는 대상을 뽑아
 * 순서대로 부르고, 시작과 끝을 로그에 남기는 일만 한다.
 */
@Component
public class ReadingCloseBatch {

    private static final Logger log = LoggerFactory.getLogger(ReadingCloseBatch.class);

    public static final String BATCH_ID = "READING_CLOSE";
    public static final String BATCH_NM = "검침 마감";

    @Resource
    private ReadingService readingService;

    @Resource
    private BatchLogService batchLogService;

    @Scheduled(cron = "0 0 1 25 * *")
    public void run() {
        execute(BatchDateUtil.currentYm(), "스케줄러");
    }

    /**
     * 재실행 화면도 이 메서드를 부른다.
     *
     * 이미 마감한 구역은 대상에서 빠지므로 두 번 실행해도 마감은 한 번이다.
     * 검침이 다 안 들어온 구역은 예외가 올라오고, 그 구역만 다음으로 넘어간다.
     */
    public int execute(String planYm, String runBy) {
        BatchLogVO batchLog = batchLogService.start(BATCH_ID, BATCH_NM, planYm, runBy);
        int closeCnt = 0;
        try {
            List<ReadingPlanVO> planList = readingService.getPlanList(planYm, null);
            for (int i = 0; i < planList.size(); i++) {
                ReadingPlanVO plan = planList.get(i);
                if (plan.isClosed()) {
                    continue;
                }
                try {
                    readingService.closeReading(planYm, plan.getAreaCd(), runBy);
                    closeCnt++;
                } catch (Exception e) {
                    // 구역 하나가 틀어져도 나머지는 처리한다. 예외는 로그로만 남긴다.
                    log.error("구역 마감 실패 - " + planYm + " " + plan.getAreaCd()
                            + " : " + e.getMessage());
                }
            }
            batchLogService.success(batchLog, closeCnt);
        } catch (Exception e) {
            log.error("검침 마감 배치 실패 - " + planYm, e);
            batchLogService.fail(batchLog, e.getMessage());
        }
        return closeCnt;
    }
}
