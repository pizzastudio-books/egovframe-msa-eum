package kr.go.waterbill.event;

/** 수납 서비스가 보낸 사건. 19.3절. */
public class PaymentEvent {

    private String eventId;
    private String eventType;
    private String billYm;
    private String custNo;
    private long paySeq;
    private long payAmt;
    private String payWayCd;
    private String cancelRsnCd;
    private String regId;

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public String getBillYm() { return billYm; }
    public void setBillYm(String billYm) { this.billYm = billYm; }

    public String getCustNo() { return custNo; }
    public void setCustNo(String custNo) { this.custNo = custNo; }

    public long getPaySeq() { return paySeq; }
    public void setPaySeq(long paySeq) { this.paySeq = paySeq; }

    public long getPayAmt() { return payAmt; }
    public void setPayAmt(long payAmt) { this.payAmt = payAmt; }

    public String getPayWayCd() { return payWayCd; }
    public void setPayWayCd(String payWayCd) { this.payWayCd = payWayCd; }

    public String getCancelRsnCd() { return cancelRsnCd; }
    public void setCancelRsnCd(String cancelRsnCd) { this.cancelRsnCd = cancelRsnCd; }

    public String getRegId() { return regId; }
    public void setRegId(String regId) { this.regId = regId; }
}
