package kr.go.waterbill.billing.calc;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 요금 계산 결과.
 *
 * 화면에도 이 값이 그대로 나가고 tb_bill · tb_bill_detail · tb_bill_step 에도 이 값이
 * 그대로 들어간다. 16장에서 계산을 분리한 뒤에는 이 모양이 서비스 사이를 오간다.
 */
public class CalcResult {

    private String useTypeCd;
    private BigDecimal useTon;

    private BigDecimal baseFee;      // 기본료
    private BigDecimal useFee;       // 구간별 사용료 합계
    private BigDecimal waterFee;     // 상수도료 = 기본료 + 사용료
    private BigDecimal sewerFee;     // 하수도료
    private BigDecimal fundFee;      // 물이용부담금
    private BigDecimal discountRate; // 감면율 (퍼센트)
    private BigDecimal discountAmt;  // 감면액
    private BigDecimal totalAmt;     // 총액

    private List<CalcStep> stepList = new ArrayList<CalcStep>();

    public String getUseTypeCd() { return useTypeCd; }
    public void setUseTypeCd(String useTypeCd) { this.useTypeCd = useTypeCd; }
    public BigDecimal getUseTon() { return useTon; }
    public void setUseTon(BigDecimal useTon) { this.useTon = useTon; }
    public BigDecimal getBaseFee() { return baseFee; }
    public void setBaseFee(BigDecimal baseFee) { this.baseFee = baseFee; }
    public BigDecimal getUseFee() { return useFee; }
    public void setUseFee(BigDecimal useFee) { this.useFee = useFee; }
    public BigDecimal getWaterFee() { return waterFee; }
    public void setWaterFee(BigDecimal waterFee) { this.waterFee = waterFee; }
    public BigDecimal getSewerFee() { return sewerFee; }
    public void setSewerFee(BigDecimal sewerFee) { this.sewerFee = sewerFee; }
    public BigDecimal getFundFee() { return fundFee; }
    public void setFundFee(BigDecimal fundFee) { this.fundFee = fundFee; }
    public BigDecimal getDiscountRate() { return discountRate; }
    public void setDiscountRate(BigDecimal discountRate) { this.discountRate = discountRate; }
    public BigDecimal getDiscountAmt() { return discountAmt; }
    public void setDiscountAmt(BigDecimal discountAmt) { this.discountAmt = discountAmt; }
    public BigDecimal getTotalAmt() { return totalAmt; }
    public void setTotalAmt(BigDecimal totalAmt) { this.totalAmt = totalAmt; }

    public List<CalcStep> getStepList() {
        return Collections.unmodifiableList(stepList);
    }

    public void setStepList(List<CalcStep> stepList) {
        this.stepList = stepList == null ? new ArrayList<CalcStep>() : stepList;
    }

    public int getStepCount() {
        return stepList.size();
    }
}
