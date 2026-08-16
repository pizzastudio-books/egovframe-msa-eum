package kr.go.waterbill.billing;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 고지 한 건. tb_bill.
 *
 * 뒤쪽 필드는 목록 화면에서 이름을 보여 주려고 조인해 온 것이다. 수용가·구역·용도·
 * 공통코드 네 곳을 조인한다. 13장에서 경계를 그을 때 이 조인이 걸린다.
 */
public class BillVO {

    private String billYm;
    private String custNo;
    private BigDecimal useTon;
    private BigDecimal waterFee;
    private BigDecimal sewerFee;
    private BigDecimal fundFee;
    private BigDecimal discountAmt;
    private BigDecimal totalAmt;
    private Date dueDt;
    private String payStatCd;
    private Date calcDt;

    // 조인해 온 값
    private String custNm;
    private String areaCd;
    private String areaNm;
    private String useTypeCd;
    private String useTypeNm;
    private String payStatNm;
    private String fullAddr;
    private String noticeNo;        // 고지서 번호 = 부과연월 + 수용가번호
    private BigDecimal adjustAmt;   // 조정 합계

    public String getBillYm() { return billYm; }
    public void setBillYm(String billYm) { this.billYm = billYm; }
    public String getCustNo() { return custNo; }
    public void setCustNo(String custNo) { this.custNo = custNo; }
    public BigDecimal getUseTon() { return useTon; }
    public void setUseTon(BigDecimal useTon) { this.useTon = useTon; }
    public BigDecimal getWaterFee() { return waterFee; }
    public void setWaterFee(BigDecimal waterFee) { this.waterFee = waterFee; }
    public BigDecimal getSewerFee() { return sewerFee; }
    public void setSewerFee(BigDecimal sewerFee) { this.sewerFee = sewerFee; }
    public BigDecimal getFundFee() { return fundFee; }
    public void setFundFee(BigDecimal fundFee) { this.fundFee = fundFee; }
    public BigDecimal getDiscountAmt() { return discountAmt; }
    public void setDiscountAmt(BigDecimal discountAmt) { this.discountAmt = discountAmt; }
    public BigDecimal getTotalAmt() { return totalAmt; }
    public void setTotalAmt(BigDecimal totalAmt) { this.totalAmt = totalAmt; }
    public Date getDueDt() { return dueDt; }
    public void setDueDt(Date dueDt) { this.dueDt = dueDt; }
    public String getPayStatCd() { return payStatCd; }
    public void setPayStatCd(String payStatCd) { this.payStatCd = payStatCd; }
    public Date getCalcDt() { return calcDt; }
    public void setCalcDt(Date calcDt) { this.calcDt = calcDt; }

    public String getCustNm() { return custNm; }
    public void setCustNm(String custNm) { this.custNm = custNm; }
    public String getAreaCd() { return areaCd; }
    public void setAreaCd(String areaCd) { this.areaCd = areaCd; }
    public String getAreaNm() { return areaNm; }
    public void setAreaNm(String areaNm) { this.areaNm = areaNm; }
    public String getUseTypeCd() { return useTypeCd; }
    public void setUseTypeCd(String useTypeCd) { this.useTypeCd = useTypeCd; }
    public String getUseTypeNm() { return useTypeNm; }
    public void setUseTypeNm(String useTypeNm) { this.useTypeNm = useTypeNm; }
    public String getPayStatNm() { return payStatNm; }
    public void setPayStatNm(String payStatNm) { this.payStatNm = payStatNm; }
    public String getFullAddr() { return fullAddr; }
    public void setFullAddr(String fullAddr) { this.fullAddr = fullAddr; }
    public String getNoticeNo() { return noticeNo; }
    public void setNoticeNo(String noticeNo) { this.noticeNo = noticeNo; }
    public BigDecimal getAdjustAmt() { return adjustAmt; }
    public void setAdjustAmt(BigDecimal adjustAmt) { this.adjustAmt = adjustAmt; }
}
