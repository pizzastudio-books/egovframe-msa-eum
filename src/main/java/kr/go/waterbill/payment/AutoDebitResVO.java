package kr.go.waterbill.payment;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 자동이체 결과 (tb_auto_debit_res).
 *
 * 결과 코드 — 10 정상 · 20 잔액부족 · 30 계좌오류.
 * 정상만 수납으로 넣는다. 나머지는 미납으로 남는다.
 */
public class AutoDebitResVO {

    private Long reqSeq;
    private String custNo;
    private String resCd;
    private BigDecimal resAmt;
    private Date resDt;

    /* 조인해서 담아 오는 값 */
    private String billYm;
    private String custNm;
    private String resNm;

    public Long getReqSeq() { return reqSeq; }
    public void setReqSeq(Long reqSeq) { this.reqSeq = reqSeq; }
    public String getCustNo() { return custNo; }
    public void setCustNo(String custNo) { this.custNo = custNo; }
    public String getResCd() { return resCd; }
    public void setResCd(String resCd) { this.resCd = resCd; }
    public BigDecimal getResAmt() { return resAmt; }
    public void setResAmt(BigDecimal resAmt) { this.resAmt = resAmt; }
    public Date getResDt() { return resDt; }
    public void setResDt(Date resDt) { this.resDt = resDt; }

    public String getBillYm() { return billYm; }
    public void setBillYm(String billYm) { this.billYm = billYm; }
    public String getCustNm() { return custNm; }
    public void setCustNm(String custNm) { this.custNm = custNm; }
    public String getResNm() { return resNm; }
    public void setResNm(String resNm) { this.resNm = resNm; }
}
