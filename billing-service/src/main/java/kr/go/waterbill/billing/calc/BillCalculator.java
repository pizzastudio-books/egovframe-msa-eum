package kr.go.waterbill.billing.calc;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * 상수도 요금 계산.
 *
 * 스프링에 묶여 있지 않고 데이터베이스도 보지 않는다. 입력은 사용량·용도·단가표·감면율이고
 * 출력은 누진 구간별 산정 내역과 합계다. 요금에 이의가 들어오면 이 클래스가 낸 구간 내역을
 * 그대로 민원인에게 보여 준다.
 *
 * 16장에서 이 클래스를 별도 서비스로 분리한다. 그래서 여기에는 스프링 어노테이션도 매퍼
 * 호출도 넣지 않았다. 같은 검침 데이터에 같은 요금이 나오는지 대조할 때 이 클래스만 있으면 된다.
 *
 * 계산 순서는 조례에 적힌 순서 그대로다.
 *   1. 누진 구간마다 그 구간에 걸린 사용량을 구해 사용료를 더한다
 *   2. 상수도료 = 기본료 + 사용료
 *   3. 하수도료 = 상수도료 × 하수도 요율. 원 단위 아래는 버린다
 *   4. 물이용부담금 = 사용량 × 부담금 단가
 *   5. 감면액 = 상수도료 × 감면율. 감면은 상수도료에만 걸린다. 원 단위 아래는 버린다
 *   6. 청구액 = 상수도료 + 하수도료 + 물이용부담금 - 감면액. 10원 미만은 절사한다
 */
public class BillCalculator {

    private static final int SCALE = 0;
    private static final RoundingMode MODE = RoundingMode.DOWN;

    private static final BigDecimal ONE = new BigDecimal("1");
    private static final BigDecimal TEN = new BigDecimal("10");
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    public CalcResult calculate(String useTypeCd, BigDecimal useTon, TariffVO tariff,
                                List<TariffStepVO> stepList, BigDecimal discountRate) {

        if (useTypeCd == null || useTypeCd.length() == 0) {
            throw new IllegalArgumentException("용도 코드가 없다");
        }
        if (useTon == null) {
            throw new IllegalArgumentException("사용량이 없다");
        }
        if (useTon.compareTo(BigDecimal.ZERO) < 0) {
            // 역주행 검침이면 사용량이 음수로 들어온다. 이상 검침으로 걸러 낸 다음 부과한다.
            throw new IllegalArgumentException("사용량이 음수다: " + useTon.toPlainString());
        }
        if (tariff == null) {
            throw new IllegalArgumentException("단가표가 없다: " + useTypeCd);
        }
        if (!useTypeCd.equals(tariff.getUseTypeCd())) {
            throw new IllegalArgumentException(
                    "용도와 단가표가 어긋난다: " + useTypeCd + " / " + tariff.getUseTypeCd());
        }
        if (stepList == null || stepList.isEmpty()) {
            throw new IllegalArgumentException("누진 구간이 없다: " + useTypeCd);
        }

        BigDecimal rate = discountRate == null ? BigDecimal.ZERO : discountRate;
        if (rate.compareTo(BigDecimal.ZERO) < 0 || rate.compareTo(HUNDRED) > 0) {
            throw new IllegalArgumentException("감면율이 0에서 100 사이가 아니다: " + rate.toPlainString());
        }

        List<TariffStepVO> steps = new ArrayList<TariffStepVO>(stepList);
        for (int i = 0; i < steps.size(); i++) {
            if (!useTypeCd.equals(steps.get(i).getUseTypeCd())) {
                throw new IllegalArgumentException(
                        "다른 용도의 구간이 섞여 있다: " + steps.get(i).getUseTypeCd());
            }
        }
        Collections.sort(steps, new Comparator<TariffStepVO>() {
            public int compare(TariffStepVO a, TariffStepVO b) {
                return a.getStepNo() - b.getStepNo();
            }
        });

        List<CalcStep> calcSteps = new ArrayList<CalcStep>();
        BigDecimal useFee = BigDecimal.ZERO;

        for (int i = 0; i < steps.size(); i++) {
            TariffStepVO step = steps.get(i);
            BigDecimal stepTon = stepTon(useTon, step);
            if (stepTon.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            BigDecimal stepAmt = stepTon.multiply(step.getUnitPrice()).setScale(SCALE, MODE);
            calcSteps.add(new CalcStep(step.getStepNo(), stepTon, step.getUnitPrice(), stepAmt));
            useFee = useFee.add(stepAmt);
        }

        BigDecimal baseFee = tariff.getBaseFee().setScale(SCALE, MODE);
        BigDecimal waterFee = baseFee.add(useFee).setScale(SCALE, MODE);
        BigDecimal sewerFee = waterFee.multiply(tariff.getSewerRate()).setScale(SCALE, MODE);
        BigDecimal fundFee = useTon.multiply(tariff.getWaterFund()).setScale(SCALE, MODE);

        // 감면은 상수도료에만 걸린다. 하수도료와 물이용부담금은 감면 전 금액 기준이다.
        BigDecimal discountAmt = waterFee.multiply(rate).divide(HUNDRED, SCALE, MODE);

        BigDecimal totalAmt = floorTen(
                waterFee.add(sewerFee).add(fundFee).subtract(discountAmt));

        CalcResult result = new CalcResult();
        result.setUseTypeCd(useTypeCd);
        result.setUseTon(useTon);
        result.setBaseFee(baseFee);
        result.setUseFee(useFee);
        result.setWaterFee(waterFee);
        result.setSewerFee(sewerFee);
        result.setFundFee(fundFee);
        result.setDiscountRate(rate);
        result.setDiscountAmt(discountAmt);
        result.setTotalAmt(totalAmt);
        result.setStepList(calcSteps);
        return result;
    }

    /**
     * 이 구간에 걸린 사용량.
     *
     * from_ton 과 to_ton 은 고지서에 그대로 찍히는 표기값이라 0~20, 21~30, 31~ 로 들어 있다.
     * 계산은 '20톤 초과 30톤 이하' 로 하므로 from_ton 이 0이 아니면 1을 빼고 셈한다.
     * 이 규칙을 어기면 두 번째 구간이 한 톤씩 모자란다.
     *
     * 마지막 구간은 to_ton 이 비어 있어야 한다. 상한이 들어 있으면 그 위 사용량이 어디에도
     * 안 잡힌다. 2016년에 그렇게 올린 단가표로 한 달치가 덜 나갔다.
     */
    private BigDecimal stepTon(BigDecimal useTon, TariffStepVO step) {
        BigDecimal upper = useTon;
        if (step.getToTon() != null && step.getToTon().compareTo(useTon) < 0) {
            upper = step.getToTon();
        }
        BigDecimal lower = BigDecimal.ZERO;
        if (step.getFromTon().compareTo(BigDecimal.ZERO) > 0) {
            lower = step.getFromTon().subtract(ONE);
        }
        return upper.subtract(lower);
    }

    /** 청구액은 10원 미만을 절사한다. */
    private BigDecimal floorTen(BigDecimal amount) {
        return amount.divide(TEN, SCALE, MODE).multiply(TEN).setScale(SCALE, MODE);
    }
}
