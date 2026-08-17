package kr.go.waterbill.check;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kr.go.waterbill.batch.BatchLogService;
import kr.go.waterbill.batch.BatchLogVO;

/**
 * 정합성 점검 배치. 19.5절에서 만들었다.
 *
 * 대조 다섯 가지를 돌려 어긋난 건을 목록에 올린다. 금액이 맞는 건만 자동 보정으로
 * 표시하고, 금액이 걸린 건은 사람이 확인하도록 남긴다.
 *
 * 어긋난 건이 0 건이어도 실행 이력을 남긴다. 안 돈 것과 어긋남이 없는 것이 같은
 * 기록으로 남으면 안 된다(11.5절).
 */
@Service
public class ConsistencyBatch {

    public static final String BATCH_ID = "CONSISTENCY";
    private static final String BATCH_NM = "정합성 점검";

    private static final Logger log = LoggerFactory.getLogger(ConsistencyBatch.class);

    @Resource
    private ConsistencyMapper consistencyMapper;

    @Resource
    private BatchLogService batchLogService;

    /**
     * 유예 시간. 사건이 브로커를 지나 처리되는 데 걸리는 시간보다 길고,
     * 사람이 확인할 때까지 걸리는 시간보다 짧아야 한다.
     */
    @Value("${check.grace.minutes:10}")
    private int graceMinutes;

    @Transactional
    public int execute(String targetYm, String runBy) {
        BatchLogVO batchLog = batchLogService.start(BATCH_ID, BATCH_NM, targetYm, runBy);
        String checkYmd = new SimpleDateFormat("yyyyMMdd").format(new Date());
        int found = 0;
        int auto = 0;

        try {
            // 1. 수납은 있는데 고지가 미납. 금액이 안 걸리므로 자동 보정 대상이다
            for (Map<String, Object> row : consistencyMapper.selectPaidButUnbilled(targetYm, graceMinutes)) {
                add(checkYmd, "PAID_NOT_BILLED", row,
                        "수납 " + row.get("pay_seq") + " 이 있는데 고지가 미납이다", "AUTO");
                found++;
                auto++;
            }

            // 2. 고지는 수납인데 수납 행이 없다. 금액을 확인해야 한다
            for (Map<String, Object> row : consistencyMapper.selectBilledButUnpaid(targetYm, graceMinutes)) {
                add(checkYmd, "BILLED_NOT_PAID", row,
                        "고지가 수납인데 수납 행이 없다", "MANUAL");
                found++;
            }

            // 3. 고지는 수납인데 미납이 살아 있다. 상태만 다르므로 자동 보정 대상이다
            for (Map<String, Object> row : consistencyMapper.selectPaidButArrearAlive(targetYm, graceMinutes)) {
                add(checkYmd, "PAID_ARREAR_ALIVE", row,
                        "고지가 수납인데 미납이 " + row.get("stat_cd") + " 로 남아 있다", "AUTO");
                found++;
                auto++;
            }

            // 4. 취소했는데 미납이 안 되살아났다. 가산금이 걸리므로 사람이 본다
            for (Map<String, Object> row : consistencyMapper.selectCanceledButArrearGone(targetYm, graceMinutes)) {
                add(checkYmd, "CANCELED_ARREAR_GONE", row,
                        "수납 " + row.get("pay_seq") + " 을 취소했는데 고지가 수납으로 남아 있다",
                        "MANUAL");
                found++;
            }

            // 5. 결제원 결과는 정상인데 수납이 없다. 19.1절 사고가 남기는 자국이다
            for (Map<String, Object> row : consistencyMapper.selectDebitWithoutPayment(targetYm)) {
                add(checkYmd, "DEBIT_NOT_PAID", row,
                        "결제원 결과는 정상인데 수납 행이 없다. 금액 " + row.get("pay_amt"),
                        "MANUAL");
                found++;
            }

            batchLogService.success(batchLog, found, found - auto);
            log.info("정합성 점검 끝. 어긋남={}건 자동 보정 대상={}건 사람 확인={}건",
                    new Object[] { Integer.valueOf(found), Integer.valueOf(auto),
                            Integer.valueOf(found - auto) });
            return found;

        } catch (RuntimeException e) {
            batchLogService.fail(batchLog, e.getMessage());
            throw e;
        }
    }

    private void add(String checkYmd, String checkType, Map<String, Object> row,
                     String detail, String fixKind) {
        Map<String, Object> item = new HashMap<String, Object>();
        item.put("checkYmd", checkYmd);
        item.put("checkType", checkType);
        item.put("billYm", row.get("bill_ym"));
        item.put("custNo", row.get("cust_no"));
        item.put("detail", detail);
        item.put("fixKind", fixKind);
        consistencyMapper.insertCheckItem(item);
    }

    /** 19.5절 화면이 쓴다. 오늘 목록에 몇 건이 올랐나. */
    public int countToday() {
        return consistencyMapper.countCheckItem(
                new SimpleDateFormat("yyyyMMdd").format(new Date()));
    }

    /** 대조 조회 다섯 개의 실행 시간. 인덱스를 더 둘지 판단할 근거다. */
    public List<Map<String, Object>> timeQueries(String targetYm) {
        final String ymForTiming = targetYm;
        java.util.ArrayList<Map<String, Object>> out =
                new java.util.ArrayList<Map<String, Object>>();
        out.add(timeOne("수납-고지", new Runnable() {
            public void run() { consistencyMapper.selectPaidButUnbilled(targetYm, graceMinutes); }
        }));
        out.add(timeOne("고지-수납", new Runnable() {
            public void run() { consistencyMapper.selectBilledButUnpaid(targetYm, graceMinutes); }
        }));
        out.add(timeOne("수납-미납", new Runnable() {
            public void run() { consistencyMapper.selectPaidButArrearAlive(targetYm, graceMinutes); }
        }));
        out.add(timeOne("취소-미납", new Runnable() {
            public void run() { consistencyMapper.selectCanceledButArrearGone(targetYm, graceMinutes); }
        }));
        out.add(timeOne("결제원-수납", new Runnable() {
            public void run() { consistencyMapper.selectDebitWithoutPayment(ymForTiming); }
        }));
        return out;
    }

    private Map<String, Object> timeOne(String name, Runnable query) {
        long start = System.currentTimeMillis();
        query.run();
        long elapsed = System.currentTimeMillis() - start;
        Map<String, Object> row = new HashMap<String, Object>();
        row.put("name", name);
        row.put("ms", Long.valueOf(elapsed));
        log.info("대조 조회 {} {}밀리초", name, Long.valueOf(elapsed));
        return row;
    }
}
