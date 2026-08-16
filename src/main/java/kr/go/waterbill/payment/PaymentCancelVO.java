package kr.go.waterbill.payment;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 수납 취소 (tb_payment_cancel).
 *
 * 취소 사유 코드 — 10 이중 납부 · 20 착오 납부 · 30 금액 오류 · 40 연계 오류.
 */
public class PaymentCancelVO {

    private Long cancelSeq;
    private Long paySeq;
    private Date cancelDt;
    private BigDecimal cancelAmt;
    private String reasonCd;
    private String regId;
    private Date regDt;

    /* 조인해서 담아 오는 값 */
    private String billYm;
    private String custNo;
    private String custNm;
    private Date payDt;
    private BigDecimal payAmt;
    private String payWayCd;
    private String reasonNm;

    public String getCancelDtStr() { return DisplayUtil.date(cancelDt); }

    public String getCancelAmtStr() { return DisplayUtil.amount(cancelAmt); }

    public Long getCancelSeq() { return cancelSeq; }
    public void setCancelSeq(Long cancelSeq) { this.cancelSeq = cancelSeq; }
    public Long getPaySeq() { return paySeq; }
    public void setPaySeq(Long paySeq) { this.paySeq = paySeq; }
    public Date getCancelDt() { return cancelDt; }
    public void setCancelDt(Date cancelDt) { this.cancelDt = cancelDt; }
    public BigDecimal getCancelAmt() { return cancelAmt; }
    public void setCancelAmt(BigDecimal cancelAmt) { this.cancelAmt = cancelAmt; }
    public String getReasonCd() { return reasonCd; }
    public void setReasonCd(String reasonCd) { this.reasonCd = reasonCd; }
    public String getRegId() { return regId; }
    public void setRegId(String regId) { this.regId = regId; }
    public Date getRegDt() { return regDt; }
    public void setRegDt(Date regDt) { this.regDt = regDt; }

    public String getBillYm() { return billYm; }
    public void setBillYm(String billYm) { this.billYm = billYm; }
    public String getCustNo() { return custNo; }
    public void setCustNo(String custNo) { this.custNo = custNo; }
    public String getCustNm() { return custNm; }
    public void setCustNm(String custNm) { this.custNm = custNm; }
    public Date getPayDt() { return payDt; }
    public void setPayDt(Date payDt) { this.payDt = payDt; }
    public BigDecimal getPayAmt() { return payAmt; }
    public void setPayAmt(BigDecimal payAmt) { this.payAmt = payAmt; }
    public String getPayWayCd() { return payWayCd; }
    public void setPayWayCd(String payWayCd) { this.payWayCd = payWayCd; }
    public String getReasonNm() { return reasonNm; }
    public void setReasonNm(String reasonNm) { this.reasonNm = reasonNm; }
}
