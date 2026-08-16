package kr.go.waterbill.arrear;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 미납 독촉 (tb_arrear_notice).
 *
 * 독촉 코드 — 10 1차 독촉 · 20 2차 독촉 · 30 단수 예고.
 * 단수 예고는 12개월 이상 밀린 수용가에게만 나간다.
 */
public class ArrearNoticeVO {

    private Long noticeSeq;
    private String custNo;
    private Date noticeDt;
    private String noticeCd;
    private BigDecimal totalAmt;
    private String sendYn;

    /* 조인해서 담아 오는 값 */
    private String custNm;
    private String addr;
    private String mobileNo;
    private int arrearCnt;
    private int maxOverMonth;
    private String noticeNm;

    public String getNoticeDtStr() {
        return kr.go.waterbill.payment.DisplayUtil.date(noticeDt);
    }

    public String getTotalAmtStr() {
        return kr.go.waterbill.payment.DisplayUtil.amount(totalAmt);
    }

    public Long getNoticeSeq() { return noticeSeq; }
    public void setNoticeSeq(Long noticeSeq) { this.noticeSeq = noticeSeq; }
    public String getCustNo() { return custNo; }
    public void setCustNo(String custNo) { this.custNo = custNo; }
    public Date getNoticeDt() { return noticeDt; }
    public void setNoticeDt(Date noticeDt) { this.noticeDt = noticeDt; }
    public String getNoticeCd() { return noticeCd; }
    public void setNoticeCd(String noticeCd) { this.noticeCd = noticeCd; }
    public BigDecimal getTotalAmt() { return totalAmt; }
    public void setTotalAmt(BigDecimal totalAmt) { this.totalAmt = totalAmt; }
    public String getSendYn() { return sendYn; }
    public void setSendYn(String sendYn) { this.sendYn = sendYn; }

    public String getCustNm() { return custNm; }
    public void setCustNm(String custNm) { this.custNm = custNm; }
    public String getAddr() { return addr; }
    public void setAddr(String addr) { this.addr = addr; }
    public String getMobileNo() { return mobileNo; }
    public void setMobileNo(String mobileNo) { this.mobileNo = mobileNo; }
    public int getArrearCnt() { return arrearCnt; }
    public void setArrearCnt(int arrearCnt) { this.arrearCnt = arrearCnt; }
    public int getMaxOverMonth() { return maxOverMonth; }
    public void setMaxOverMonth(int maxOverMonth) { this.maxOverMonth = maxOverMonth; }
    public String getNoticeNm() { return noticeNm; }
    public void setNoticeNm(String noticeNm) { this.noticeNm = noticeNm; }
}
