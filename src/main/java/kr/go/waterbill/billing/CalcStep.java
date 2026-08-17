package kr.go.waterbill.billing;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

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

    /**
     * 16.3 절에서 더했다. 계산이 망 건너에서 오면서 이 객체를 JSON 에서 되살려야 한다.
     * 어느 칸이 어느 자리인지 이름으로 알려 준다.
     */
    @JsonCreator
    public CalcStep(@JsonProperty("stepNo") int stepNo,
                    @JsonProperty("stepTon") BigDecimal stepTon,
                    @JsonProperty("unitPrice") BigDecimal unitPrice,
                    @JsonProperty("stepAmt") BigDecimal stepAmt) {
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
