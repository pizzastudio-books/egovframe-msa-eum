package kr.go.waterbill.arrear;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 미납 (tb_arrear).
 *
 * 상태 코드 — 10 미납 · 20분납 · 30 결손 · 40 완납.
 * 수납되면 40 으로 바꾸고, 수납을 취소하면 10 으로 되돌린다.
 */
public class ArrearVO {

    private String billYm;
    private String custNo;
    private BigDecimal arrearAmt;
    private BigDecimal interestAmt;
    private int overMonth;
    private String statCd;
    private Date updDt;

    /* 조인해서 담아 오는 값 */
    private String custNm;
    private String addr;
    private String mobileNo;
    private String areaCd;
    private Date dueDt;
    private BigDecimal totalAmt;
    private String statNm;

    /** 화면에 보일 청구 합계. 미납 원금과 가산금을 더한 값이다. */
    public BigDecimal getSumAmt() {
        BigDecimal amt = arrearAmt == null ? BigDecimal.ZERO : arrearAmt;
        BigDecimal interest = interestAmt == null ? BigDecimal.ZERO : interestAmt;
        return amt.add(interest);
    }

    /*
     * 화면에 뿌릴 서식.
     *
     * 서식 클래스가 수납 패키지에 있다. 2013년에 수납 화면을 먼저 만들면서 거기에 두었고
     * 미납 화면이 그대로 가져다 썼다. 미납이 수납을 참조하는 부분이 여기 하나다.
     * 14장에서 연결된 부분을 잴 때 이 참조가 잡힌다.
     */

    public String getArrearAmtStr() {
        return kr.go.waterbill.payment.DisplayUtil.amount(arrearAmt);
    }

    public String getInterestAmtStr() {
        return kr.go.waterbill.payment.DisplayUtil.amount(interestAmt);
    }

    public String getSumAmtStr() {
        return kr.go.waterbill.payment.DisplayUtil.amount(getSumAmt());
    }

    public String getDueDtStr() {
        return kr.go.waterbill.payment.DisplayUtil.date(dueDt);
    }

    public String getUpdDtStr() {
        return kr.go.waterbill.payment.DisplayUtil.dateTime(updDt);
    }

    public String getBillYm() { return billYm; }
    public void setBillYm(String billYm) { this.billYm = billYm; }
    public String getCustNo() { return custNo; }
    public void setCustNo(String custNo) { this.custNo = custNo; }
    public BigDecimal getArrearAmt() { return arrearAmt; }
    public void setArrearAmt(BigDecimal arrearAmt) { this.arrearAmt = arrearAmt; }
    public BigDecimal getInterestAmt() { return interestAmt; }
    public void setInterestAmt(BigDecimal interestAmt) { this.interestAmt = interestAmt; }
    public int getOverMonth() { return overMonth; }
    public void setOverMonth(int overMonth) { this.overMonth = overMonth; }
    public String getStatCd() { return statCd; }
    public void setStatCd(String statCd) { this.statCd = statCd; }
    public Date getUpdDt() { return updDt; }
    public void setUpdDt(Date updDt) { this.updDt = updDt; }

    public String getCustNm() { return custNm; }
    public void setCustNm(String custNm) { this.custNm = custNm; }
    public String getAddr() { return addr; }
    public void setAddr(String addr) { this.addr = addr; }
    public String getMobileNo() { return mobileNo; }
    public void setMobileNo(String mobileNo) { this.mobileNo = mobileNo; }
    public String getAreaCd() { return areaCd; }
    public void setAreaCd(String areaCd) { this.areaCd = areaCd; }
    public Date getDueDt() { return dueDt; }
    public void setDueDt(Date dueDt) { this.dueDt = dueDt; }
    public BigDecimal getTotalAmt() { return totalAmt; }
    public void setTotalAmt(BigDecimal totalAmt) { this.totalAmt = totalAmt; }
    public String getStatNm() { return statNm; }
    public void setStatNm(String statNm) { this.statNm = statNm; }
}
