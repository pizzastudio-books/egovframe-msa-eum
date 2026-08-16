package kr.go.waterbill.external;

import java.util.Date;

/** 문자 발송 이력 (tb_sms_log). */
public class SmsLogVO {

    private Long smsSeq;
    private String custNo;
    private String mobileNo;
    private String msg;
    private Date sendDt;
    private String resultCd;   // 00 정상 · 90 실패

    public Long getSmsSeq() { return smsSeq; }
    public void setSmsSeq(Long smsSeq) { this.smsSeq = smsSeq; }
    public String getCustNo() { return custNo; }
    public void setCustNo(String custNo) { this.custNo = custNo; }
    public String getMobileNo() { return mobileNo; }
    public void setMobileNo(String mobileNo) { this.mobileNo = mobileNo; }
    public String getMsg() { return msg; }
    public void setMsg(String msg) { this.msg = msg; }
    public Date getSendDt() { return sendDt; }
    public void setSendDt(Date sendDt) { this.sendDt = sendDt; }
    public String getResultCd() { return resultCd; }
    public void setResultCd(String resultCd) { this.resultCd = resultCd; }
}
