package kr.go.waterbill.billing;

import java.math.BigDecimal;

/**
 * 누진 구간별 산정 내역. tb_bill_step.
 *
 * 계산이 끝난 뒤 CalcStep 을 그대로 옮겨 담는다. 16장에서 같은 검침 데이터에 같은 요금이
 * 나오는지 대조할 때 이 표를 맞춰 본다.
 */
public class BillStepVO {

    private String billYm;
    private String custNo;
    private int stepNo;
    private BigDecimal stepTon;
    private BigDecimal unitPrice;
    private BigDecimal stepAmt;

    public BillStepVO() {
    }

    public BillStepVO(String billYm, String custNo, CalcStep step) {
        this.billYm = billYm;
        this.custNo = custNo;
        this.stepNo = step.getStepNo();
        this.stepTon = step.getStepTon();
        this.unitPrice = step.getUnitPrice();
        this.stepAmt = step.getStepAmt();
    }

    public String getBillYm() { return billYm; }
    public void setBillYm(String billYm) { this.billYm = billYm; }
    public String getCustNo() { return custNo; }
    public void setCustNo(String custNo) { this.custNo = custNo; }
    public int getStepNo() { return stepNo; }
    public void setStepNo(int stepNo) { this.stepNo = stepNo; }
    public BigDecimal getStepTon() { return stepTon; }
    public void setStepTon(BigDecimal stepTon) { this.stepTon = stepTon; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public BigDecimal getStepAmt() { return stepAmt; }
    public void setStepAmt(BigDecimal stepAmt) { this.stepAmt = stepAmt; }
}
