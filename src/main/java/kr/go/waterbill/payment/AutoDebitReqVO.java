package kr.go.waterbill.payment;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 자동이체 청구 파일 (tb_auto_debit_req).
 *
 * 금융결제원에 보내는 청구 내역의 머리 정보다. 실제 명세는 file_path 가 가리키는
 * 고정길이 텍스트 파일에 들어 있다. 파일은 서버 로컬 디스크에 쌓인다.
 */
public class AutoDebitReqVO {

    private Long reqSeq;
    private String billYm;
    private Date reqDt;
    private int reqCnt;
    private BigDecimal reqAmt;
    private String filePath;
    private String sendYn;

    public Long getReqSeq() { return reqSeq; }
    public void setReqSeq(Long reqSeq) { this.reqSeq = reqSeq; }
    public String getBillYm() { return billYm; }
    public void setBillYm(String billYm) { this.billYm = billYm; }
    public Date getReqDt() { return reqDt; }
    public void setReqDt(Date reqDt) { this.reqDt = reqDt; }
    public int getReqCnt() { return reqCnt; }
    public void setReqCnt(int reqCnt) { this.reqCnt = reqCnt; }
    public BigDecimal getReqAmt() { return reqAmt; }
    public void setReqAmt(BigDecimal reqAmt) { this.reqAmt = reqAmt; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public String getSendYn() { return sendYn; }
    public void setSendYn(String sendYn) { this.sendYn = sendYn; }
}
