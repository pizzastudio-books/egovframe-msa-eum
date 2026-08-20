package kr.go.waterbill.billing;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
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
import kr.go.waterbill.common.Paging;

/**
 * 요금 산정.
 *
 * 검침 마감을 확인하고, 단가표를 읽고, BillCalculator를 불러 계산하고,
 * tb_bill · tb_bill_detail · tb_bill_step에 넣는다. 계산 자체는 이 클래스에 없다.
 * 16장에서 BillCalculator만 별도 서비스로 옮기고 이 클래스는 본체에 남는다.
 */
@Service
public class BillingService {

    private static final Logger log = LoggerFactory.getLogger(BillingService.class);

    /** 고지 상세 항목 코드. 공통코드 그룹 BILLITEM과 같아야 한다. */
    public static final String ITEM_BASE = "10";
    public static final String ITEM_USE = "20";
    public static final String ITEM_SEWER = "30";
    public static final String ITEM_FUND = "40";

    /** 조정 코드. 공통코드 그룹 ADJUST와 같아야 한다. */
    public static final String ADJUST_MINUS = "10";
    public static final String ADJUST_PLUS = "20";
    public static final String ADJUST_BACK = "30";

    /** 납부 상태. 10 미납 · 20 수납 · 30 취소. */
    public static final String PAY_STAT_UNPAID = "10";

    private static final BigDecimal TEN = new BigDecimal("10");

    /**
     * 부과 요약 파일을 떨어뜨리는 부분. 결재 올릴 때 이 파일을 첨부한다.
     * 경로가 코드에 하드코딩되어 있고 서버 로컬 디스크를 본다. 3장과 10장에서 걸린다.
     */
    private static final String BILLING_DIR = "/data/attach/billing";

    @Resource
    private BillMapper billMapper;

    @Resource
    private BillLinkService billLinkService;

    /**
     * 스프링 빈이 아니다. 데이터베이스도 안 보고 설정도 안 읽는다.
     * 16장에서 이 클래스만 새 서비스로 옮긴다.
     */
    @Resource
    private BillingClient billingClient;

    /**
     * 새 서비스로 보낼 비율. 16.5절의 스위치다.
     * 0이면 전부 본체가 계산하고 100이면 전부 새 서비스가 계산한다.
     */
    @Value("${billing.split.percent:0}")
    private int splitPercent;

    /** 되돌아갈 자리. 비율이 100이 되고 한 달이 지나면 지운다. */
    private final BillCalculator localCalculator = new BillCalculator();

    /**
     * 단가표를 프로세스 안 맵에 담아 둔다. 부과할 때 수만 건이 같은 단가표를 보기 때문에
     * 2014년에 넣었다. 단가표를 고쳐도 서버를 다시 실행하기 전에는 반영되지 않고,
     * 프로세스가 여럿이면 프로세스마다 따로 담긴다. 10장에서 이 문제를 다룬다.
     */
    private final Map<String, TariffVO> tariffCache = new HashMap<String, TariffVO>();
    private final Map<String, List<TariffStepVO>> stepCache =
            new HashMap<String, List<TariffStepVO>>();

    // ── 부과 ──────────────────────────────────────────────────────

    /**
     * 구역 하나를 부과한다. 검침이 마감된 구역만 받는다.
     *
     * 구역 하나가 트랜잭션 하나다. 수용가 수천 건이 한 트랜잭션에 들어간다.
     * 16장에서 계산을 분리하면 이 트랜잭션 경계가 문제가 된다.
     */
    /**
     * 구역 하나를 부과한다.
     *
     * 16.2절에서 순서를 바꿨다. 그 전에는 이 메서드 전체가 트랜잭션 하나였고
     * 그 안에서 건마다 계산했다. 계산이 네트워크 호출이 된 지금 그대로 두면
     * 트랜잭션이 열린 채로 망을 수천 번 다녀오게 된다.
     *
     * 지금은 세 토막이다.
     *   1. 대상과 단가표를 읽는다 (트랜잭션 외부)
     *   2. 요금 산정 서비스에 한 번에 보내 계산을 마친다 (트랜잭션 외부)
     *   3. 결과만 저장한다 (트랜잭션 안)
     *
     * 저장 구간에는 네트워크 호출이 없다. 상대가 느려도 트랜잭션 유지 시간이 안 늘어난다.
     */
    public int calculateArea(String billYm, String areaCd, String regId) {
        String closeYn = billMapper.selectReadingCloseYn(billYm, areaCd);
        if (!"Y".equals(closeYn)) {
            throw new IllegalStateException("검침이 마감되지 않은 구역이다: " + areaCd + " " + billYm);
        }

        Date dueDt = dueDateOf(billYm);
        List<BillTargetVO> targetList = billMapper.selectTargetList(billYm, areaCd);

        // 1단계. 단가표를 읽어 요청을 만든다
        List<BillTargetVO> okList = new ArrayList<BillTargetVO>();
        List<BillingClient.CalcInput> inputList = new ArrayList<BillingClient.CalcInput>();
        for (int i = 0; i < targetList.size(); i++) {
            BillTargetVO target = targetList.get(i);
            TariffVO tariff = getTariff(target.getBillYm(), target.getUseTypeCd());
            if (tariff == null) {
                // 단가표가 없으면 그 건만 건너뛴다. 부과 자체를 중단하지는 않는다.
                log.warn("단가표가 없다 billYm={} useTypeCd={} custNo={}",
                        new Object[] { target.getBillYm(), target.getUseTypeCd(), target.getCustNo() });
                continue;
            }
            List<TariffStepVO> stepList = getTariffStepList(tariff.getTariffYm(), target.getUseTypeCd());
            okList.add(target);
            inputList.add(new BillingClient.CalcInput(target.getUseTypeCd(), target.getUseTon(),
                    tariff, stepList, target.getDiscountRate(),
                    target.getBillYm() + "-" + target.getCustNo()));
        }

        // 2단계. 계산. 여기가 유일한 네트워크 호출이고 트랜잭션 외부다.
        //
        // 16.5절의 비율 스위치가 여기서 걸린다. 수용가 번호로 나누므로 같은
        // 수용가는 늘 같은 쪽으로 간다. 무작위로 나누면 이번 달과 지난달이
        // 다른 쪽으로 가서, 금액이 달라졌을 때 계산 차이인지 검침값 차이인지
        // 못 가린다.
        List<CalcResult> resultList = calculateSplit(okList, inputList);

        // 3단계. 저장
        int count = saveAll(okList, resultList, dueDt);
        BigDecimal sum = BigDecimal.ZERO;
        for (int i = 0; i < resultList.size(); i++) {
            sum = sum.add(resultList.get(i).getTotalAmt());
        }

        log.info("부과 완료 billYm={} areaCd={} 건수={} 합계={} 담당={}",
                new Object[] { billYm, areaCd, Integer.valueOf(count), sum, regId });

        writeSummaryFile(billYm, areaCd, count, sum, regId);
        billLinkService.sendBillSummary(billYm, areaCd, count, sum);
        return count;
    }

    /**
     * 비율만큼만 새 서비스로 보낸다. 나머지는 본체가 계산한다.
     *
     * {@code billing.split.percent} 가 0이면 전부 본체이고 100이면 전부 새 서비스다.
     * 이 값이 15.3절의 롤백 스위치다. 0으로 내리면 본체 계산으로 돌아온다.
     */
    private List<CalcResult> calculateSplit(List<BillTargetVO> targetList,
                                            List<BillingClient.CalcInput> inputList) {

        List<CalcResult> out = new ArrayList<CalcResult>(inputList.size());
        List<BillingClient.CalcInput> remote = new ArrayList<BillingClient.CalcInput>();
        List<Integer> remoteIdx = new ArrayList<Integer>();

        for (int i = 0; i < inputList.size(); i++) {
            out.add(null);
            if (toNewService(targetList.get(i).getCustNo())) {
                remote.add(inputList.get(i));
                remoteIdx.add(Integer.valueOf(i));
            } else {
                BillingClient.CalcInput in = inputList.get(i);
                out.set(i, localCalculator.calculate(in.useTypeCd, in.useTon,
                        in.tariff, in.stepList, in.discountRate));
            }
        }
        if (!remote.isEmpty()) {
            List<CalcResult> got = billingClient.calculateAll(remote);
            for (int i = 0; i < got.size(); i++) {
                out.set(remoteIdx.get(i).intValue(), got.get(i));
            }
        }
        log.info("계산 배분 새서비스={}건 본체={}건 비율={}",
                new Object[] { Integer.valueOf(remote.size()),
                               Integer.valueOf(inputList.size() - remote.size()),
                               Integer.valueOf(splitPercent) });
        return out;
    }

    /** 수용가 번호의 끝 두 자리로 나눈다. 같은 수용가는 늘 같은 쪽이다. */
    private boolean toNewService(String custNo) {
        if (splitPercent <= 0) {
            return false;
        }
        if (splitPercent >= 100) {
            return true;
        }
        int key = Math.abs(custNo.hashCode()) % 100;
        return key < splitPercent;
    }

    /** 저장만 한다. 네트워크 호출이 없으므로 상대 상태에 안 걸린다. */
    @Transactional
    protected int saveAll(List<BillTargetVO> targetList, List<CalcResult> resultList, Date dueDt) {
        int count = 0;
        for (int i = 0; i < targetList.size(); i++) {
            saveBill(targetList.get(i), resultList.get(i), dueDt);
            count++;
        }
        return count;
    }

    /** 한 건만 다시 부과한다. 조정 담당자가 상세 화면에서 누른다. */
    @Transactional
    public BillVO recalculate(String billYm, String custNo) {
        BillTargetVO target = billMapper.selectTarget(billYm, custNo);
        if (target == null) {
            throw new IllegalStateException("검침 실적이 없다: " + billYm + " " + custNo);
        }
        BillVO bill = calculateOne(target, dueDateOf(billYm));
        applyAdjust(billYm, custNo);
        return bill;
    }

    private BillVO calculateOne(BillTargetVO target, Date dueDt) {
        TariffVO tariff = getTariff(target.getBillYm(), target.getUseTypeCd());
        if (tariff == null) {
            log.warn("단가표가 없다 billYm={} useTypeCd={} custNo={}",
                    new Object[] { target.getBillYm(), target.getUseTypeCd(), target.getCustNo() });
            return null;
        }
        List<TariffStepVO> stepList = getTariffStepList(tariff.getTariffYm(), target.getUseTypeCd());

        // 16.3절에서 바뀌었다. 같은 프로세스 안의 호출이 네트워크 호출이 됐다.
        CalcResult result = billingClient.calculate(
                target.getUseTypeCd(), target.getUseTon(), tariff, stepList,
                target.getDiscountRate());

        return saveBill(target, result, dueDt);
    }

    /** 계산 결과를 저장한다. 네트워크 호출이 없다. */
    private BillVO saveBill(BillTargetVO target, CalcResult result, Date dueDt) {
        BillVO bill = new BillVO();
        bill.setBillYm(target.getBillYm());
        bill.setCustNo(target.getCustNo());
        bill.setUseTon(result.getUseTon());
        bill.setWaterFee(result.getWaterFee());
        bill.setSewerFee(result.getSewerFee());
        bill.setFundFee(result.getFundFee());
        bill.setDiscountAmt(result.getDiscountAmt());
        bill.setTotalAmt(result.getTotalAmt());
        bill.setDueDt(dueDt);
        bill.setPayStatCd(PAY_STAT_UNPAID);
        billMapper.insertBill(bill);

        saveDetail(bill, result);
        saveStep(bill, result);
        return bill;
    }

    /**
     * 고지서에 항목별로 찍히는 금액이다. 네 가지 항목만 넣는다.
     * 감면액은 상세에 항목이 없고 tb_bill.discount_amt에만 담긴다.
     */
    private void saveDetail(BillVO bill, CalcResult result) {
        billMapper.deleteBillDetail(bill.getBillYm(), bill.getCustNo());

        List<BillDetailVO> list = new ArrayList<BillDetailVO>();
        list.add(new BillDetailVO(bill.getBillYm(), bill.getCustNo(), ITEM_BASE, result.getBaseFee()));
        list.add(new BillDetailVO(bill.getBillYm(), bill.getCustNo(), ITEM_USE, result.getUseFee()));
        list.add(new BillDetailVO(bill.getBillYm(), bill.getCustNo(), ITEM_SEWER, result.getSewerFee()));
        list.add(new BillDetailVO(bill.getBillYm(), bill.getCustNo(), ITEM_FUND, result.getFundFee()));
        for (int i = 0; i < list.size(); i++) {
            billMapper.insertBillDetail(list.get(i));
        }
    }

    private void saveStep(BillVO bill, CalcResult result) {
        billMapper.deleteBillStep(bill.getBillYm(), bill.getCustNo());

        List<CalcStep> steps = result.getStepList();
        for (int i = 0; i < steps.size(); i++) {
            billMapper.insertBillStep(
                    new BillStepVO(bill.getBillYm(), bill.getCustNo(), steps.get(i)));
        }
    }

    // ── 요금 조정 ─────────────────────────────────────────────────

    /**
     * 조정을 넣고 총액을 다시 구한다.
     *
     * 감액은 음수, 증액은 양수로 뒤집어 저장한다. 소급은 담당자가 넣은 부호를 그대로 둔다.
     * 소급 조정은 지난달 요금을 이번 달에 얹거나 덜어 내는 것이라 두 가지 방향이 다 나온다.
     */
    @Transactional
    public void addAdjust(BillAdjustVO adjust) {
        if (adjust.getAdjustAmt() == null) {
            throw new IllegalArgumentException("조정 금액이 없다");
        }
        BillVO bill = billMapper.selectBill(adjust.getBillYm(), adjust.getCustNo());
        if (bill == null) {
            throw new IllegalStateException("부과 내역이 없다: "
                    + adjust.getBillYm() + " " + adjust.getCustNo());
        }

        BigDecimal amt = adjust.getAdjustAmt();
        if (ADJUST_MINUS.equals(adjust.getAdjustCd())) {
            amt = amt.abs().negate();
        } else if (ADJUST_PLUS.equals(adjust.getAdjustCd())) {
            amt = amt.abs();
        }
        adjust.setAdjustAmt(amt.setScale(0, RoundingMode.DOWN));

        billMapper.insertAdjust(adjust);
        applyAdjust(adjust.getBillYm(), adjust.getCustNo());
    }

    /**
     * 조정 합계를 산정 금액에 얹어 tb_bill.total_amt를 다시 쓴다.
     *
     * 산정 금액은 10원 미만을 절사한 뒤 조정을 더한다. 조정이 없으면 부과할 때와 같은
     * 값이 나온다. 조정 금액은 담당자가 10원 단위로 넣는다.
     */
    private void applyAdjust(String billYm, String custNo) {
        BillVO bill = billMapper.selectBill(billYm, custNo);
        if (bill == null) {
            return;
        }
        BigDecimal adjustSum = billMapper.selectAdjustSum(billYm, custNo);
        if (adjustSum == null) {
            adjustSum = BigDecimal.ZERO;
        }
        BigDecimal base = bill.getWaterFee()
                .add(bill.getSewerFee())
                .add(bill.getFundFee())
                .subtract(bill.getDiscountAmt())
                .divide(TEN, 0, RoundingMode.DOWN)
                .multiply(TEN);

        BigDecimal total = base.add(adjustSum);
        if (total.compareTo(BigDecimal.ZERO) < 0) {
            total = BigDecimal.ZERO;
        }
        bill.setTotalAmt(total);
        billMapper.updateBillTotal(bill);
    }

    // ── 조회 ─────────────────────────────────────────────────────

    public List<BillVO> getBillList(BillSearchVO search, Paging paging) {
        paging.setTotalCount(billMapper.selectBillCount(search));
        return billMapper.selectBillList(search, paging);
    }

    public BillVO getBill(String billYm, String custNo) {
        return billMapper.selectBill(billYm, custNo);
    }

    public List<BillDetailVO> getDetailList(String billYm, String custNo) {
        return billMapper.selectBillDetailList(billYm, custNo);
    }

    public List<BillStepVO> getStepList(String billYm, String custNo) {
        return billMapper.selectBillStepList(billYm, custNo);
    }

    public List<BillAdjustVO> getAdjustList(String billYm, String custNo) {
        return billMapper.selectAdjustList(billYm, custNo);
    }

    public List<String> getClosedAreaList(String billYm) {
        return billMapper.selectClosedAreaList(billYm);
    }

    // ── 단가표 ────────────────────────────────────────────────────

    private TariffVO getTariff(String billYm, String useTypeCd) {
        String key = billYm + ":" + useTypeCd;
        TariffVO tariff = tariffCache.get(key);
        if (tariff == null) {
            tariff = billMapper.selectTariff(billYm, useTypeCd);
            if (tariff != null) {
                tariffCache.put(key, tariff);
            }
        }
        return tariff;
    }

    private List<TariffStepVO> getTariffStepList(String tariffYm, String useTypeCd) {
        String key = tariffYm + ":" + useTypeCd;
        List<TariffStepVO> list = stepCache.get(key);
        if (list == null) {
            list = billMapper.selectTariffStepList(tariffYm, useTypeCd);
            stepCache.put(key, list);
        }
        return list;
    }

    /** 단가표를 고친 뒤 담당자가 부르는 자리다. 지금은 서버를 다시 실행해야 확실히 반영된다. */
    public void clearTariffCache() {
        tariffCache.clear();
        stepCache.clear();
    }

    // ── 납부 마감일 ───────────────────────────────────────────────

    /**
     * 납부 마감일은 부과 다음 달 25일이다. 검침 다음 달 25일과 같다.
     * 202605로 부과하면 2026-06-25가 마감일이 된다.
     */
    public static Date dueDateOf(String billYm) {
        if (billYm == null || billYm.length() != 6) {
            throw new IllegalArgumentException("부과 연월이 여섯 자리가 아니다: " + billYm);
        }
        int year = Integer.parseInt(billYm.substring(0, 4));
        int month = Integer.parseInt(billYm.substring(4, 6));

        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(year, month - 1, 1);
        cal.add(Calendar.MONTH, 1);
        cal.set(Calendar.DAY_OF_MONTH, 25);
        return cal.getTime();
    }

    // ── 결재용 요약 파일 ──────────────────────────────────────────

    /**
     * 부과 결과를 요약해 파일로 떨어뜨린다. 경로가 코드에 하드코딩되어 있다.
     * 파일이 안 써져도 부과는 끝난 것으로 본다. 로그만 남기고 넘어간다.
     */
    private void writeSummaryFile(String billYm, String areaCd, int count,
                                  BigDecimal sum, String regId) {
        BufferedWriter writer = null;
        try {
            File dir = new File(BILLING_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            File file = new File(dir, billYm + "_" + areaCd + ".txt");
            writer = new BufferedWriter(
                    new OutputStreamWriter(new FileOutputStream(file, true), "UTF-8"));

            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            writer.write(format.format(new Date()));
            writer.write("\t부과연월=" + billYm);
            writer.write("\t구역=" + areaCd);
            writer.write("\t건수=" + count);
            writer.write("\t합계=" + sum.toPlainString());
            writer.write("\t담당=" + regId);
            writer.newLine();
        } catch (Exception e) {
            log.error("부과 요약 파일을 쓰지 못했다 billYm=" + billYm + " areaCd=" + areaCd, e);
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (Exception e) {
                    log.error("부과 요약 파일을 닫지 못했다", e);
                }
            }
        }
    }
}
