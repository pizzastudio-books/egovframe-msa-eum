package kr.go.waterbill.billing;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 요금 조정. tb_bill_adjust.
 *
 * 조정 코드는 공통코드 그룹 ADJUST 다. 10 감액 · 20 증액 · 30 소급.
 * 저장할 때 감액은 음수, 증액은 양수로 뒤집는다. 소급은 담당자가 넣은 부호를 그대로 둔다.
 * 그래야 조정 합계를 그냥 더해 total_amt 를 다시 구할 수 있다.
 */
public class BillAdjustVO {

    private Long adjustSeq;
    private String billYm;
    private String custNo;
    private String adjustCd;
    private BigDecimal adjustAmt;
    private String reason;
    private String regId;
    private Date regDt;

    private String adjustNm;  // 조인해 온 값
    private String custNm;

    public Long getAdjustSeq() { return adjustSeq; }
    public void setAdjustSeq(Long adjustSeq) { this.adjustSeq = adjustSeq; }
    public String getBillYm() { return billYm; }
    public void setBillYm(String billYm) { this.billYm = billYm; }
    public String getCustNo() { return custNo; }
    public void setCustNo(String custNo) { this.custNo = custNo; }
    public String getAdjustCd() { return adjustCd; }
    public void setAdjustCd(String adjustCd) { this.adjustCd = adjustCd; }
    public BigDecimal getAdjustAmt() { return adjustAmt; }
    public void setAdjustAmt(BigDecimal adjustAmt) { this.adjustAmt = adjustAmt; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getRegId() { return regId; }
    public void setRegId(String regId) { this.regId = regId; }
    public Date getRegDt() { return regDt; }
    public void setRegDt(Date regDt) { this.regDt = regDt; }
    public String getAdjustNm() { return adjustNm; }
    public void setAdjustNm(String adjustNm) { this.adjustNm = adjustNm; }
    public String getCustNm() { return custNm; }
    public void setCustNm(String custNm) { this.custNm = custNm; }
}
