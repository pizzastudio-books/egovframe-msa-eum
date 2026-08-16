package kr.go.waterbill.payment;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 수납 (tb_payment).
 *
 * 뒤쪽 필드는 화면에 보이려고 tb_bill 과 tb_cust 를 조인해서 담아 오는 값이다.
 * 수납 테이블에는 없다. 13장에서 경계를 그을 때 이 조인이 문제가 된다.
 */
public class PaymentVO {

    private Long paySeq;
    private String billYm;
    private String custNo;
    private Date payDt;
    private BigDecimal payAmt;
    private String payWayCd;
    private String kftcSeq;
    private String cancelYn;
    private Date regDt;

    /* 조인해서 담아 오는 값 */
    private String custNm;
    private String areaCd;
    private BigDecimal totalAmt;
    private Date dueDt;
    private String payStatCd;
    private String payWayNm;

    /* 화면에 그대로 뿌리는 값. JSTL core 만 쓰기 때문에 서식은 여기서 만든다 */

    public String getPayDtStr() { return DisplayUtil.date(payDt); }

    public String getDueDtStr() { return DisplayUtil.date(dueDt); }

    public String getPayAmtStr() { return DisplayUtil.amount(payAmt); }

    public String getTotalAmtStr() { return DisplayUtil.amount(totalAmt); }

    public Long getPaySeq() { return paySeq; }
    public void setPaySeq(Long paySeq) { this.paySeq = paySeq; }
    public String getBillYm() { return billYm; }
    public void setBillYm(String billYm) { this.billYm = billYm; }
    public String getCustNo() { return custNo; }
    public void setCustNo(String custNo) { this.custNo = custNo; }
    public Date getPayDt() { return payDt; }
    public void setPayDt(Date payDt) { this.payDt = payDt; }
    public BigDecimal getPayAmt() { return payAmt; }
    public void setPayAmt(BigDecimal payAmt) { this.payAmt = payAmt; }
    public String getPayWayCd() { return payWayCd; }
    public void setPayWayCd(String payWayCd) { this.payWayCd = payWayCd; }
    public String getKftcSeq() { return kftcSeq; }
    public void setKftcSeq(String kftcSeq) { this.kftcSeq = kftcSeq; }
    public String getCancelYn() { return cancelYn; }
    public void setCancelYn(String cancelYn) { this.cancelYn = cancelYn; }
    public Date getRegDt() { return regDt; }
    public void setRegDt(Date regDt) { this.regDt = regDt; }

    public String getCustNm() { return custNm; }
    public void setCustNm(String custNm) { this.custNm = custNm; }
    public String getAreaCd() { return areaCd; }
    public void setAreaCd(String areaCd) { this.areaCd = areaCd; }
    public BigDecimal getTotalAmt() { return totalAmt; }
    public void setTotalAmt(BigDecimal totalAmt) { this.totalAmt = totalAmt; }
    public Date getDueDt() { return dueDt; }
    public void setDueDt(Date dueDt) { this.dueDt = dueDt; }
    public String getPayStatCd() { return payStatCd; }
    public void setPayStatCd(String payStatCd) { this.payStatCd = payStatCd; }
    public String getPayWayNm() { return payWayNm; }
    public void setPayWayNm(String payWayNm) { this.payWayNm = payWayNm; }
}
