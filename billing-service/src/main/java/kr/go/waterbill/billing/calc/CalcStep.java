package kr.go.waterbill.billing.calc;

import java.math.BigDecimal;

/**
 * 누진 구간 하나의 산정 내역.
 *
 * 값이 한 번 담기면 바뀌지 않는다. 그대로 tb_bill_step 에 들어가고 고지서에도 찍힌다.
 */
public class CalcStep {

    private final int stepNo;
    private final BigDecimal stepTon;
    private final BigDecimal unitPrice;
    private final BigDecimal stepAmt;

    public CalcStep(int stepNo, BigDecimal stepTon, BigDecimal unitPrice, BigDecimal stepAmt) {
        this.stepNo = stepNo;
        this.stepTon = stepTon;
        this.unitPrice = unitPrice;
        this.stepAmt = stepAmt;
    }

    public int getStepNo() { return stepNo; }
    public BigDecimal getStepTon() { return stepTon; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public BigDecimal getStepAmt() { return stepAmt; }

    @Override
    public String toString() {
        return stepNo + "구간 " + stepTon.toPlainString() + "톤 × "
                + unitPrice.toPlainString() + "원 = " + stepAmt.toPlainString() + "원";
    }
}
