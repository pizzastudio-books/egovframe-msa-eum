package kr.go.waterbill.payment;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 자동이체 신청 (tb_auto_debit) 과 청구 대상.
 *
 * 청구 파일을 만들 때 tb_bill 을 조인해서 이번 달 미납분을 함께 담아 온다.
 * 계좌번호가 암호화 없이 들어 있다. 13장 개인정보 점검에서 걸린다.
 */
public class AutoDebitVO {

    private String custNo;
    private String bankCd;
    private String accountNo;
    private String holderNm;
    private Date applyDt;
    private Date cancelDt;
    private String useYn;

    /* 조인해서 담아 오는 값 */
    private String custNm;
    private String billYm;
    private BigDecimal totalAmt;
    private Date dueDt;

    public String getCustNo() { return custNo; }
    public void setCustNo(String custNo) { this.custNo = custNo; }
    public String getBankCd() { return bankCd; }
    public void setBankCd(String bankCd) { this.bankCd = bankCd; }
    public String getAccountNo() { return accountNo; }
    public void setAccountNo(String accountNo) { this.accountNo = accountNo; }
    public String getHolderNm() { return holderNm; }
    public void setHolderNm(String holderNm) { this.holderNm = holderNm; }
    public Date getApplyDt() { return applyDt; }
    public void setApplyDt(Date applyDt) { this.applyDt = applyDt; }
    public Date getCancelDt() { return cancelDt; }
    public void setCancelDt(Date cancelDt) { this.cancelDt = cancelDt; }
    public String getUseYn() { return useYn; }
    public void setUseYn(String useYn) { this.useYn = useYn; }

    public String getCustNm() { return custNm; }
    public void setCustNm(String custNm) { this.custNm = custNm; }
    public String getBillYm() { return billYm; }
    public void setBillYm(String billYm) { this.billYm = billYm; }
    public BigDecimal getTotalAmt() { return totalAmt; }
    public void setTotalAmt(BigDecimal totalAmt) { this.totalAmt = totalAmt; }
    public Date getDueDt() { return dueDt; }
    public void setDueDt(Date dueDt) { this.dueDt = dueDt; }
}
