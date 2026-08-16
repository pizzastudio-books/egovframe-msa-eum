package kr.go.waterbill.batch;

import javax.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import kr.go.waterbill.notice.NoticeService;

/**
 * 고지서 발송 배치. 매월 25일 03시.
 *
 * 요금 산정 배치가 02시에 끝나 있어야 한다. 끝났는지는 그달 tb_bill 건수로 확인한다.
 * 건수가 0이면 로그만 남기고 넘어간다.
 *
 * 중복 발송을 막는 장치가 없다. 같은 연월로 두 번 실행하면 PDF 는 덮어쓰지만 문자는
 * 2번 나간다. 2021년 7월에 실제로 일어난 일이고 11장의 사고다.
 *
 * PDF 생성과 문자 발송은 고지 묶음의 NoticeService 가 한다.
 */
@Component
public class NoticeBatch {

    private static final Logger log = LoggerFactory.getLogger(NoticeBatch.class);

    public static final String BATCH_ID = "NOTICE";
    public static final String BATCH_NM = "고지서 발송";

    @Resource
    private NoticeService noticeService;

    @Resource
    private BatchMapper batchMapper;

    @Resource
    private BatchLogService batchLogService;

    @Scheduled(cron = "0 0 3 25 * *")
    public void run() {
        execute(BatchDateUtil.currentYm(), "스케줄러");
    }

    public int execute(String billYm, String runBy) {
        int openCnt = batchMapper.selectOpenPlanCount(billYm);
        if (openCnt > 0) {
            batchLogService.skip(BATCH_ID, BATCH_NM, billYm, runBy,
                    "검침 마감이 안 끝난 구역이 " + openCnt + "개라 고지서를 만들지 않았다.");
            return 0;
        }
        int billCnt = batchMapper.selectBillCount(billYm);
        if (billCnt == 0) {
            batchLogService.skip(BATCH_ID, BATCH_NM, billYm, runBy,
                    "요금 산정 결과가 없어 고지서를 만들지 않았다.");
            return 0;
        }

        BatchLogVO batchLog = batchLogService.start(BATCH_ID, BATCH_NM, billYm, runBy);
        int sendCnt = 0;
        try {
            int madeCnt = noticeService.makeNoticeAll(billYm);
            log.info("고지서 생성 {}건 - {}", Integer.valueOf(madeCnt), billYm);

            sendCnt = noticeService.sendAll(billYm);
            batchLogService.success(batchLog, sendCnt);
        } catch (Exception e) {
            log.error("고지서 발송 배치 실패 - " + billYm, e);
            batchLogService.fail(batchLog, e.getMessage());
        }
        return sendCnt;
    }
}
