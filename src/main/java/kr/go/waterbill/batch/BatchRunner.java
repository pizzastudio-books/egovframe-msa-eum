package kr.go.waterbill.batch;

import java.text.SimpleDateFormat;
import java.util.Calendar;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.support.ClassPathXmlApplicationContext;

/**
 * 배치 하나만 실행하고 끝나는 진입점. 11.3 절에서 만들었다.
 *
 * 크론잡 파드는 명령을 실행한 뒤 종료되어야 한다. 그런데 지금 이미지는 외장 톰캣이
 * WAR 를 실행하는 구조라 톰캣이 안 끝난다. 그래서 톰캣을 거치지 않고 스프링 컨텍스트만
 * 만들어 배치를 부르고 끝낸다.
 *
 * 웹 설정은 안 읽는다. {@code root-context.xml} 의 데이터 소스와 매퍼만 쓴다.
 * 스케줄러 설정도 안 읽는다. 읽으면 이 파드에서도 @Scheduled 가 돈다.
 *
 * <pre>
 *   java -cp ... kr.go.waterbill.batch.BatchRunner READING_CLOSE 202607
 *   java -cp ... kr.go.waterbill.batch.BatchRunner BILLING          (대상 연월은 지난달)
 * </pre>
 *
 * 종료 코드
 *   0  정상으로 끝났거나 건너뛰었다
 *   1  실패했다. 크론잡의 backoffLimit 이 0 이라 다시 실행하지 않는다
 *   2  이미 실행 중이거나 끝난 대상이다
 *   3  인자가 틀렸다
 */
public final class BatchRunner {

    private static final Logger log = LoggerFactory.getLogger(BatchRunner.class);

    private BatchRunner() {
    }

    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("배치 식별자가 없습니다. READING_CLOSE · BILLING · NOTICE · ARREAR"
                    + " · AUTODEBIT_REQ · AUTODEBIT_RES · CONSISTENCY");
            System.exit(3);
        }

        String batchId = args[0];
        String targetYm = args.length >= 2 ? args[1] : lastMonth();

        // 배치에는 들어오는 요청이 없다. 대신 무엇을 몇 번째로 돌렸는지를 식별자로
        // 삼는다. 그러면 한 회차에서 난 로그가 다 같은 값을 단다(20.3절)
        kr.go.waterbill.sys.RequestId.put(batchId + "-" + targetYm);

        ClassPathXmlApplicationContext context = null;
        int exitCode = 0;
        try {
            context = new ClassPathXmlApplicationContext("classpath:config/root-context.xml");
            log.info("배치 실행기 시작 - {} 대상 {}", batchId, targetYm);
            int procCnt = run(context, batchId, targetYm);
            log.info("배치 실행기 끝 - {} 대상 {} 처리 {}건",
                    new Object[] { batchId, targetYm, Integer.valueOf(procCnt) });

        } catch (BatchLogService.AlreadyRunException e) {
            log.warn("{}", e.getMessage());
            exitCode = 2;
        } catch (IllegalArgumentException e) {
            log.error("{}", e.getMessage());
            exitCode = 3;
        } catch (Exception e) {
            log.error("배치가 실패했습니다 - " + batchId + " 대상 " + targetYm, e);
            exitCode = 1;
        } finally {
            if (context != null) {
                context.close();
            }
        }
        System.exit(exitCode);
    }

    private static int run(ClassPathXmlApplicationContext context,
                           String batchId, String targetYm) {

        String runBy = "cronjob";
        if (ReadingCloseBatch.BATCH_ID.equals(batchId)) {
            return context.getBean(ReadingCloseBatch.class).execute(targetYm, runBy);
        }
        if (BillingBatch.BATCH_ID.equals(batchId)) {
            return context.getBean(BillingBatch.class).execute(targetYm, runBy);
        }
        if (NoticeBatch.BATCH_ID.equals(batchId)) {
            return context.getBean(NoticeBatch.class).execute(targetYm, runBy);
        }
        if (ArrearBatch.BATCH_ID.equals(batchId)) {
            return context.getBean(ArrearBatch.class).execute(targetYm, runBy);
        }
        // 정합성 점검. 19.5절에서 넣었다.
        if (kr.go.waterbill.check.ConsistencyBatch.BATCH_ID.equals(batchId)) {
            return context.getBean(kr.go.waterbill.check.ConsistencyBatch.class)
                    .execute(targetYm, runBy);
        }
        // 대조 조회 다섯 개의 실행 시간만 측정한다. 목록에 안 넣는다.
        if ("CONSISTENCY_TIME".equals(batchId)) {
            context.getBean(kr.go.waterbill.check.ConsistencyBatch.class).timeQueries(targetYm);
            return 0;
        }
        // 자동이체. 19.1절에서 사고를 재현하려고 진입점을 열었다.
        if ("AUTODEBIT_REQ".equals(batchId)) {
            long seq = context.getBean(kr.go.waterbill.payment.AutoDebitService.class)
                    .makeRequestFile(targetYm);
            log.info("자동이체 청구 파일을 만들었다. 청구번호={}", Long.valueOf(seq));
            return (int) seq;
        }
        if ("AUTODEBIT_RES".equals(batchId)) {
            kr.go.waterbill.payment.AutoDebitService svc =
                    context.getBean(kr.go.waterbill.payment.AutoDebitService.class);
            int sum = 0;
            for (kr.go.waterbill.payment.AutoDebitReqVO req : svc.getRequestList(targetYm)) {
                sum = sum + svc.receiveResult(req.getReqSeq().longValue());
            }
            return sum;
        }
        throw new IllegalArgumentException("모르는 배치 식별자입니다: " + batchId);
    }

    /** 대상 연월을 안 주면 지난달로 본다. 야간 배치가 그렇게 돌아왔다. */
    private static String lastMonth() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MONTH, -1);
        return new SimpleDateFormat("yyyyMM").format(calendar.getTime());
    }
}
