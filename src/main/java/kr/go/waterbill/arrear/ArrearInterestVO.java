package kr.go.waterbill.arrear;

import java.math.BigDecimal;

/**
 * 미납 가산금 (tb_arrear_interest).
 *
 * 납부 마감일이 지나면 한 달에 1.2퍼센트를 더한다. 상한은 60개월이다.
 * 월마다 행을 하나씩 남겨서 나중에 산출 근거를 댈 수 있게 했다.
 */
public class ArrearInterestVO {

    private String billYm;
    private String custNo;
    private String calcYm;
    private BigDecimal baseAmt;
    private BigDecimal rate;
    private BigDecimal interestAmt;

    public String getBaseAmtStr() {
        return kr.go.waterbill.payment.DisplayUtil.amount(baseAmt);
    }

    public String getInterestAmtStr() {
        return kr.go.waterbill.payment.DisplayUtil.amount(interestAmt);
    }

    public String getBillYm() { return billYm; }
    public void setBillYm(String billYm) { this.billYm = billYm; }
    public String getCustNo() { return custNo; }
    public void setCustNo(String custNo) { this.custNo = custNo; }
    public String getCalcYm() { return calcYm; }
    public void setCalcYm(String calcYm) { this.calcYm = calcYm; }
    public BigDecimal getBaseAmt() { return baseAmt; }
    public void setBaseAmt(BigDecimal baseAmt) { this.baseAmt = baseAmt; }
    public BigDecimal getRate() { return rate; }
    public void setRate(BigDecimal rate) { this.rate = rate; }
    public BigDecimal getInterestAmt() { return interestAmt; }
    public void setInterestAmt(BigDecimal interestAmt) { this.interestAmt = interestAmt; }
}
