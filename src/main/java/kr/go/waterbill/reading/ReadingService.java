package kr.go.waterbill.reading;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 검침 업무.
 *
 * 이 시스템의 모든 요금은 여기에서 나온 사용량으로 계산한다. 검침이 틀리면 고지가 틀리고,
 * 고지가 틀리면 민원이 온다. 그래서 이상 검침 판단을 검침 입력과 같은 트랜잭션에서 돌린다.
 *
 * 마감은 그 달 그 구역의 검침이 전부 들어왔을 때만 된다. 마감해야 요금 산정이 돈다.
 */
@Service
public class ReadingService {

    private static final Logger log = LoggerFactory.getLogger(ReadingService.class);

    // ── 이상 검침 판단 기준 ──────────────────────────────────────
    // 2013년 개통 때 담당 계장이 정한 값이다. 그 뒤로 두 번 바꿨고 지금은 여기에 하드코딩되어 있다.
    // 값을 바꾸려면 WAR를 다시 만들어 재배포해야 한다. 9장에서 이 방식을 고친다.

    /** 지난 몇 달 평균과 비교하는가 */
    private static final int AVG_MONTHS = 6;
    /** 평균의 2배를 넘으면 급증 */
    private static final BigDecimal SURGE_RATE = new BigDecimal("2.0");
    /** 평균의 5배를 넘으면 누수 의심으로도 남긴다 */
    private static final BigDecimal LEAK_RATE = new BigDecimal("5.0");
    /** 평균의 30% 아래면 급감 */
    private static final BigDecimal DROP_RATE = new BigDecimal("0.3");
    /** 평균이 3톤 아래인 수용가는 급증·급감을 보지 않는다. 작은 수는 배수가 쉽게 튄다 */
    private static final BigDecimal MIN_AVG_TON = new BigDecimal("3");

    // 공통코드 READERR의 값이다. tb_code와 순서를 맞춰 두었다
    public static final String ERROR_LEAK = "10";     // 누수 의심
    public static final String ERROR_REVERSE = "20";  // 역주행
    public static final String ERROR_SURGE = "30";    // 급증
    public static final String ERROR_DROP = "40";     // 급감
    // 사용량 0은 2018년에 넣었다. 공통코드에는 아직 안 넣어서 화면에 코드값이 그대로 나온다
    public static final String ERROR_ZERO = "50";

    @Resource
    private ReadingMapper readingMapper;

    @Resource
    private ReadingPlanMapper readingPlanMapper;

    /**
     * 구역별 마감 진행 상황. 화면 위쪽 막대에 쓴다.
     *
     * 프로세스 안 맵이다. 서버가 한 대일 때 만들었다. 프로세스가 2개가 되면 한쪽에서 입력한
     * 것이 다른 쪽 막대에 안 보인다. 10장에서 이 문제를 다룬다.
     */
    private final Map<String, String> closeProgress = new HashMap<String, String>();

    // ── 조회 ────────────────────────────────────────────────────

    /** 화면을 처음 열었을 때 보여 줄 연월. 이번 달 계획이 없으면 가장 최근 연월이다. */
    public String getDefaultYm(String thisYm) {
        String ym = readingPlanMapper.selectDefaultPlanYm(thisYm);
        return ym == null ? thisYm : ym;
    }

    public List<ReadingPlanVO> getPlanList(String planYm, String areaCd) {
        return readingPlanMapper.selectPlanList(planYm, areaCd);
    }

    public ReadingPlanVO getPlan(String planYm, String areaCd) {
        return readingPlanMapper.selectPlan(planYm, areaCd);
    }

    public List<ReadingVO> getReadingList(ReadingSearchVO search) {
        search.setTotalCount(readingMapper.selectReadingCount(search));
        return readingMapper.selectReadingList(search);
    }

    public ReadingVO getReading(String readYm, String custNo) {
        return readingMapper.selectReading(readYm, custNo);
    }

    public List<ReadingPhotoVO> getPhotoList(String readYm, String custNo) {
        return readingMapper.selectPhotoList(readYm, custNo);
    }

    public String getProgress(String planYm, String areaCd) {
        return closeProgress.get(planYm + "-" + areaCd);
    }

    // ── 검침 입력 ───────────────────────────────────────────────

    /**
     * 검침 한 건을 넣거나 고친다.
     *
     * 사용량을 계산하고, 계량기의 마지막 지침을 고치고, 계획의 실적 수를 다시 세고,
     * 이상 검침을 다시 남긴다. 4개가 한 트랜잭션이다.
     */
    @Transactional
    public void saveReading(ReadingVO reading, String readerId) {

        if (reading.getMeterNo() == null || reading.getMeterNo().length() == 0) {
            reading.setMeterNo(readingMapper.selectMeterNo(reading.getCustNo()));
        }
        if (reading.getMeterNo() == null) {
            throw new IllegalStateException("계량기가 없는 수용가입니다: " + reading.getCustNo());
        }
        if (reading.getReadDt() == null) {
            reading.setReadDt(new Date());
        }
        reading.setReaderId(readerId);

        BigDecimal prevIdx = readingMapper.selectPrevIndex(reading.getCustNo(), reading.getReadYm());
        if (prevIdx == null) {
            prevIdx = BigDecimal.ZERO;
        }
        reading.setPrevIdx(prevIdx);

        // 그 달에 계량기를 교체했으면 사용량 계산과 역주행 판단이 둘 다 달라진다
        MeterChangeVO change =
                readingMapper.selectMeterChange(reading.getMeterNo(), reading.getReadYm());
        reading.setUseTon(calcUseTon(reading, change));

        if (readingMapper.selectReadingExists(reading.getReadYm(), reading.getCustNo()) == 0) {
            readingMapper.insertReading(reading);
        } else {
            readingMapper.updateReading(reading);
        }
        readingMapper.updateMeterLastIdx(reading.getMeterNo(), reading.getCurrIdx());

        String areaCd = reading.getAreaCd();
        if (areaCd == null || areaCd.length() == 0) {
            areaCd = readingMapper.selectAreaCd(reading.getCustNo());
        }
        readingPlanMapper.updatePlanCount(reading.getReadYm(), areaCd);

        saveErrors(reading, change);

        ReadingPlanVO plan = readingPlanMapper.selectPlan(reading.getReadYm(), areaCd);
        if (plan != null) {
            closeProgress.put(reading.getReadYm() + "-" + areaCd,
                    plan.getDoneCnt() + "/" + plan.getTargetCnt());
        }
    }

    /**
     * 사용량을 계산한다.
     *
     * 이번 지침에서 지난 지침을 뺀 값이다. 계량기를 교체한 달만 계산이 다르다.
     * 교체 전 계량기가 마지막으로 가리킨 값까지가 앞의 사용량이고, 새 계량기가 처음 가리킨
     * 값부터 이번 지침까지가 뒤의 사용량이다. 두 사용량을 더한다.
     */
    private BigDecimal calcUseTon(ReadingVO reading, MeterChangeVO change) {

        if (change == null) {
            return reading.getCurrIdx().subtract(reading.getPrevIdx());
        }

        BigDecimal before = change.getOldIdx().subtract(reading.getPrevIdx());
        BigDecimal after = reading.getCurrIdx().subtract(change.getNewIdx());
        log.info("계량기 교체 달 사용량: 수용가={} 교체전={} 교체후={}",
                new Object[]{reading.getCustNo(), before, after});
        return before.add(after);
    }

    /**
     * 이상 검침을 다시 남긴다.
     *
     * 검침을 고치면 앞서 남긴 것을 지우고 다시 넣는다. 담당자가 이미 확인한 것도 함께 지워진다.
     * 2016년 감사에서 지적받았지만 그대로 두었다.
     */
    private void saveErrors(ReadingVO reading, MeterChangeVO change) {

        readingMapper.deleteError(reading.getReadYm(), reading.getCustNo());

        BigDecimal avg = readingMapper.selectAvgTon(
                reading.getCustNo(), reading.getReadYm(), AVG_MONTHS);
        BigDecimal ton = reading.getUseTon();

        // 교체한 달은 새 계량기 지침이 지난 지침보다 작은 것이 정상이다.
        // 그 달의 역주행은 사용량이 음수인지로 본다
        boolean reverse;
        if (change == null) {
            reverse = reading.getCurrIdx().compareTo(reading.getPrevIdx()) < 0;
        } else {
            reverse = ton.compareTo(BigDecimal.ZERO) < 0;
        }

        List<String> codes = judge(ton, avg, reverse);
        for (int i = 0; i < codes.size(); i++) {
            ReadingErrorVO error = new ReadingErrorVO();
            error.setReadYm(reading.getReadYm());
            error.setCustNo(reading.getCustNo());
            error.setErrorCd(codes.get(i));
            error.setPrevAvg(avg);
            error.setCurrTon(ton);
            readingMapper.insertError(error);
        }
        if (!codes.isEmpty()) {
            log.info("이상 검침: 연월={} 수용가={} 코드={} 사용량={} 평균={}",
                    new Object[]{reading.getReadYm(), reading.getCustNo(), codes, ton, avg});
        }
    }

    /**
     * 이상 검침 판단. 위의 상수를 기준으로 삼는다.
     *
     * 한 건에 코드가 둘 이상 나올 수 있다. 급증이면서 누수 의심인 경우다.
     */
    private List<String> judge(BigDecimal ton, BigDecimal avg, boolean reverse) {

        List<String> codes = new ArrayList<String>();

        // 역주행. 지침이 줄었다. 계량기 고장이거나 교체 신고가 빠진 것이다
        if (reverse) {
            codes.add(ERROR_REVERSE);
            return codes;
        }
        // 사용량 0. 빈집이거나 계량기가 안 도는 것이다
        if (ton.compareTo(BigDecimal.ZERO) == 0) {
            codes.add(ERROR_ZERO);
            return codes;
        }
        // 지난 6개월 검침이 없으면 비교할 값이 없다. 신규 수용가가 여기에 해당한다
        if (avg == null || avg.compareTo(MIN_AVG_TON) < 0) {
            return codes;
        }
        if (ton.compareTo(avg.multiply(SURGE_RATE)) > 0) {
            codes.add(ERROR_SURGE);
            if (ton.compareTo(avg.multiply(LEAK_RATE)) > 0) {
                codes.add(ERROR_LEAK);
            }
        } else if (ton.compareTo(avg.multiply(DROP_RATE)) < 0) {
            codes.add(ERROR_DROP);
        }
        return codes;
    }

    // ── 이상 검침 확인 ──────────────────────────────────────────

    public List<ReadingErrorVO> getErrorList(ReadingSearchVO search) {
        search.setTotalCount(readingMapper.selectErrorCount(search));
        return readingMapper.selectErrorList(search);
    }

    @Transactional
    public void confirmError(String readYm, String custNo, String errorCd, String confirmId) {
        readingMapper.updateErrorConfirm(readYm, custNo, errorCd, confirmId);
    }

    // ── 마감 ────────────────────────────────────────────────────

    /**
     * 검침 마감.
     *
     * 그 달 그 구역의 검침이 전부 들어왔을 때만 된다. 하나라도 비면 마감이 안 되고,
     * 마감이 안 되면 요금 산정이 그 구역을 건너뛴다.
     */
    @Transactional
    public void closeReading(String planYm, String areaCd, String userId) {

        ReadingPlanVO plan = readingPlanMapper.selectPlan(planYm, areaCd);
        if (plan == null) {
            throw new IllegalStateException("검침 계획이 없습니다: " + planYm + " " + areaCd);
        }
        if (plan.isClosed()) {
            throw new IllegalStateException("이미 마감한 구역입니다: " + planYm + " " + areaCd);
        }

        readingPlanMapper.updatePlanCount(planYm, areaCd);
        plan = readingPlanMapper.selectPlan(planYm, areaCd);

        if (plan.getDoneCnt() < plan.getTargetCnt()) {
            throw new IllegalStateException("검침이 다 들어오지 않았습니다. "
                    + plan.getDoneCnt() + "/" + plan.getTargetCnt());
        }

        readingPlanMapper.updatePlanClose(planYm, areaCd);
        closeProgress.put(planYm + "-" + areaCd, "마감");
        log.info("검침 마감: 연월={} 구역={} 대상={} 처리자={}",
                new Object[]{planYm, areaCd, plan.getTargetCnt(), userId});
    }

    /** 요금 산정이 마감 여부를 물을 때 쓴다. */
    public boolean isClosed(String planYm, String areaCd) {
        ReadingPlanVO plan = readingPlanMapper.selectPlan(planYm, areaCd);
        return plan != null && plan.isClosed();
    }
}
