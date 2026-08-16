package kr.go.waterbill.billing;

import static org.junit.Assert.assertEquals;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/**
 * 요금 계산 테스트.
 *
 * 스프링 컨텍스트를 만들지 않고 데이터베이스도 보지 않는다. BillCalculator 하나만 확인한다.
 * 16장에서 요금 산정을 분리할 때 이 테스트가 그대로 새 서비스로 따라간다.
 *
 * 단가표는 실제로 쓰는 가정용 값을 그대로 넣었다. 2024년 11월 조례 개정 뒤 단가다.
 * 기본료 1200원, 하수도 요율 0.450, 물이용부담금 톤당 180원.
 * 누진 구간은 0~20톤 560원, 21~30톤 820원, 31톤부터 1210원이다.
 *
 * from_ton 과 to_ton 은 고지서 표기값이라 21, 31 처럼 1이 더해져 있다. 계산은
 * '20톤 초과 30톤 이하' 로 하므로 from_ton 이 0이 아니면 1을 빼고 센다.
 */
public class BillCalculatorTest {

    private static final String HOME = "10";  // 가정용

    private BillCalculator calculator;
    private TariffVO tariff;
    private List<TariffStepVO> stepList;

    @Before
    public void setUp() {
        calculator = new BillCalculator();
        tariff = tariff("1200", "0.450", "180");
        stepList = new ArrayList<TariffStepVO>();
        stepList.add(step(1, "0", "20", "560"));
        stepList.add(step(2, "21", "30", "820"));
        stepList.add(step(3, "31", null, "1210"));
    }

    /** 사용량이 0이면 기본료만 나온다. 구간 내역은 비어 있다. */
    @Test
    public void 사용량이_0이면_기본료만_나온다() {
        CalcResult result = calc("0", null);

        assertEquals(0, result.getStepCount());
        assertEquals("0", result.getUseFee().toPlainString());
        assertEquals("1200", result.getWaterFee().toPlainString());
        assertEquals("540", result.getSewerFee().toPlainString());
        assertEquals("0", result.getFundFee().toPlainString());
        assertEquals("1740", result.getTotalAmt().toPlainString());
    }

    /** 첫 번째 구간 안에서 끝나면 구간 내역이 하나다. */
    @Test
    public void 첫_번째_구간_안에서_끝난다() {
        CalcResult result = calc("10", null);

        assertEquals(1, result.getStepCount());
        assertEquals("10", result.getStepList().get(0).getStepTon().toPlainString());
        assertEquals("5600", result.getStepList().get(0).getStepAmt().toPlainString());
        assertEquals("6800", result.getWaterFee().toPlainString());
        assertEquals("3060", result.getSewerFee().toPlainString());
        assertEquals("1800", result.getFundFee().toPlainString());
        assertEquals("11660", result.getTotalAmt().toPlainString());
    }

    /** 첫 번째 구간 상한과 사용량이 같으면 다음 구간이 안 생긴다. */
    @Test
    public void 첫_번째_구간_경계에서는_다음_구간이_안_생긴다() {
        CalcResult result = calc("20", null);

        assertEquals(1, result.getStepCount());
        assertEquals("20", result.getStepList().get(0).getStepTon().toPlainString());
        assertEquals("11200", result.getUseFee().toPlainString());
        assertEquals("12400", result.getWaterFee().toPlainString());
        assertEquals("21580", result.getTotalAmt().toPlainString());
    }

    /**
     * 경계를 1톤 넘으면 두 번째 구간에 1톤만 담긴다.
     * from_ton 이 21이라고 해서 21을 빼면 여기가 0톤이 된다. 20을 빼야 맞다.
     */
    @Test
    public void 경계를_1톤_넘으면_두_번째_구간에_1톤이_담긴다() {
        CalcResult result = calc("21", null);

        assertEquals(2, result.getStepCount());
        assertEquals("20", result.getStepList().get(0).getStepTon().toPlainString());
        assertEquals("1", result.getStepList().get(1).getStepTon().toPlainString());
        assertEquals("820", result.getStepList().get(1).getStepAmt().toPlainString());
        assertEquals("12020", result.getUseFee().toPlainString());
        assertEquals("13220", result.getWaterFee().toPlainString());
    }

    /** 두 번째 구간 상한과 사용량이 같으면 세 번째 구간이 안 생긴다. */
    @Test
    public void 두_번째_구간_경계에서는_세_번째_구간이_안_생긴다() {
        CalcResult result = calc("30", null);

        assertEquals(2, result.getStepCount());
        assertEquals("10", result.getStepList().get(1).getStepTon().toPlainString());
        assertEquals("8200", result.getStepList().get(1).getStepAmt().toPlainString());
        assertEquals("19400", result.getUseFee().toPlainString());
        assertEquals("20600", result.getWaterFee().toPlainString());
    }

    /** 두 번째 구간을 1톤 넘으면 세 번째 구간에 1톤이 담긴다. */
    @Test
    public void 세_번째_구간_경계에서_1톤이_담긴다() {
        CalcResult result = calc("31", null);

        assertEquals(3, result.getStepCount());
        assertEquals("1", result.getStepList().get(2).getStepTon().toPlainString());
        assertEquals("1210", result.getStepList().get(2).getStepAmt().toPlainString());
        assertEquals("20610", result.getUseFee().toPlainString());
        assertEquals("21810", result.getWaterFee().toPlainString());
        // 21810 × 0.450 = 9814.5
        assertEquals("9814", result.getSewerFee().toPlainString());
        assertEquals("5580", result.getFundFee().toPlainString());
        // 21810 + 9814 + 5580 = 37204 이고 10원 미만을 절사한다
        assertEquals("37200", result.getTotalAmt().toPlainString());
    }

    /** 마지막 구간에는 상한이 없다. 남은 사용량을 전부 담는다. */
    @Test
    public void 마지막_구간이_남은_사용량을_전부_담는다() {
        CalcResult result = calc("50", null);

        assertEquals(3, result.getStepCount());
        assertEquals("20", result.getStepList().get(2).getStepTon().toPlainString());
        assertEquals("24200", result.getStepList().get(2).getStepAmt().toPlainString());
        assertEquals("43600", result.getUseFee().toPlainString());
        assertEquals("44800", result.getWaterFee().toPlainString());
        assertEquals("20160", result.getSewerFee().toPlainString());
        assertEquals("9000", result.getFundFee().toPlainString());
        assertEquals("73960", result.getTotalAmt().toPlainString());
    }

    /**
     * 마지막 구간에 상한이 들어 있으면 그 위 사용량이 어디에도 안 잡힌다.
     * 2016년에 그렇게 올린 단가표로 한 달치가 덜 나갔다. 단가표를 넣을 때 확인해야 한다.
     */
    @Test
    public void 마지막_구간에_상한이_있으면_넘는_사용량이_빠진다() {
        stepList.set(2, step(3, "31", "40", "1210"));

        CalcResult result = calc("50", null);

        assertEquals(3, result.getStepCount());
        assertEquals("10", result.getStepList().get(2).getStepTon().toPlainString());
        assertEquals("31500", result.getUseFee().toPlainString());
    }

    /** 감면은 상수도료에만 걸린다. 하수도료와 물이용부담금은 감면 전 금액 기준이다. */
    @Test
    public void 감면은_상수도료에만_걸린다() {
        CalcResult result = calc("10", "30.00");

        assertEquals("6800", result.getWaterFee().toPlainString());
        assertEquals("2040", result.getDiscountAmt().toPlainString());
        assertEquals("3060", result.getSewerFee().toPlainString());
        assertEquals("1800", result.getFundFee().toPlainString());
        assertEquals("9620", result.getTotalAmt().toPlainString());
    }

    /** 감면율이 100이어도 하수도료와 물이용부담금은 남는다. */
    @Test
    public void 감면율_100이면_상수도료만_사라진다() {
        CalcResult result = calc("10", "100.00");

        assertEquals("6800", result.getDiscountAmt().toPlainString());
        assertEquals("4860", result.getTotalAmt().toPlainString());
    }

    /** 원 단위 아래는 버리고 청구액은 10원 미만을 절사한다. 반올림하지 않는다. */
    @Test
    public void 원_단위는_버리고_청구액은_10원_미만을_절사한다() {
        CalcResult result = calc("21", "35.00");

        assertEquals("13220", result.getWaterFee().toPlainString());
        // 13220 × 0.450 = 5949.0
        assertEquals("5949", result.getSewerFee().toPlainString());
        assertEquals("3780", result.getFundFee().toPlainString());
        assertEquals("4627", result.getDiscountAmt().toPlainString());
        // 13220 + 5949 + 3780 - 4627 = 18322
        assertEquals("18320", result.getTotalAmt().toPlainString());
    }

    /** 구간 내역을 다 더하면 사용료가 되고, 구간 사용량을 다 더하면 사용량이 된다. */
    @Test
    public void 구간_내역을_더하면_사용료와_사용량이_맞는다() {
        CalcResult result = calc("47", null);

        BigDecimal amtSum = BigDecimal.ZERO;
        BigDecimal tonSum = BigDecimal.ZERO;
        List<CalcStep> steps = result.getStepList();
        for (int i = 0; i < steps.size(); i++) {
            amtSum = amtSum.add(steps.get(i).getStepAmt());
            tonSum = tonSum.add(steps.get(i).getStepTon());
        }
        assertEquals(result.getUseFee().toPlainString(), amtSum.toPlainString());
        assertEquals("47", tonSum.toPlainString());
    }

    /** 단가표 구간이 뒤섞여 들어와도 구간 번호 순으로 계산한다. */
    @Test
    public void 구간이_뒤섞여_들어와도_번호_순으로_계산한다() {
        Collections.reverse(stepList);

        CalcResult result = calc("50", null);

        assertEquals(1, result.getStepList().get(0).getStepNo());
        assertEquals(3, result.getStepList().get(2).getStepNo());
        assertEquals("43600", result.getUseFee().toPlainString());
    }

    /** 누진 구간이 하나뿐인 용도는 사용량 전부에 같은 단가를 매긴다. */
    @Test
    public void 구간이_하나면_사용량_전부에_같은_단가를_매긴다() {
        stepList = new ArrayList<TariffStepVO>();
        stepList.add(step(1, "0", null, "1090"));

        CalcResult result = calc("35", null);

        assertEquals(1, result.getStepCount());
        assertEquals("35", result.getStepList().get(0).getStepTon().toPlainString());
        assertEquals("38150", result.getUseFee().toPlainString());
    }

    /** 역주행 검침으로 사용량이 음수면 계산하지 않는다. */
    @Test(expected = IllegalArgumentException.class)
    public void 사용량이_음수면_계산하지_않는다() {
        calc("-3", null);
    }

    /** 용도와 단가표가 어긋나면 계산하지 않는다. */
    @Test(expected = IllegalArgumentException.class)
    public void 용도와_단가표가_어긋나면_계산하지_않는다() {
        calculator.calculate("20", new BigDecimal("10"), tariff, stepList, null);
    }

    /** 누진 구간이 없으면 계산하지 않는다. */
    @Test(expected = IllegalArgumentException.class)
    public void 누진_구간이_없으면_계산하지_않는다() {
        calculator.calculate(HOME, new BigDecimal("10"), tariff,
                new ArrayList<TariffStepVO>(), null);
    }

    /** 감면율이 100을 넘으면 계산하지 않는다. */
    @Test(expected = IllegalArgumentException.class)
    public void 감면율이_100을_넘으면_계산하지_않는다() {
        calc("10", "120.00");
    }

    // ── 도우미 ────────────────────────────────────────────────────

    private CalcResult calc(String useTon, String discountRate) {
        BigDecimal rate = discountRate == null ? null : new BigDecimal(discountRate);
        return calculator.calculate(HOME, new BigDecimal(useTon), tariff, stepList, rate);
    }

    private TariffVO tariff(String baseFee, String sewerRate, String waterFund) {
        TariffVO value = new TariffVO();
        value.setTariffYm("202605");
        value.setUseTypeCd(HOME);
        value.setBaseFee(new BigDecimal(baseFee));
        value.setSewerRate(new BigDecimal(sewerRate));
        value.setWaterFund(new BigDecimal(waterFund));
        return value;
    }

    private TariffStepVO step(int stepNo, String fromTon, String toTon, String unitPrice) {
        TariffStepVO value = new TariffStepVO();
        value.setTariffYm("202605");
        value.setUseTypeCd(HOME);
        value.setStepNo(stepNo);
        value.setFromTon(new BigDecimal(fromTon));
        value.setToTon(toTon == null ? null : new BigDecimal(toTon));
        value.setUnitPrice(new BigDecimal(unitPrice));
        return value;
    }
}
