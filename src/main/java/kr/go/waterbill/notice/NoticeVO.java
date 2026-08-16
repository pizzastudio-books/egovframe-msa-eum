package kr.go.waterbill.notice;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 고지서 발송 (tb_bill_notice).
 *
 * 목록 화면에서 수용가·부과 내역을 같이 보여 주기 때문에 tb_cust · tb_bill 의 칸도
 * 이 클래스에 담는다. 13장에서 경계를 그을 때 이 조인이 걸린다.
 */
public class NoticeVO {

    /* tb_bill_notice */
    private String billYm;
    private String custNo;
    private String pdfPath;
    private String signValue;
    private String sendTypeCd;      // 10 우편 · 20 문자 · 30 이메일
    private Date sendDt;
    private String sendStatCd;      // 00 미생성 · 10 대기 · 20 발송 · 30 실패

    /* tb_cust 에서 가져온다 */
    private String custNm;
    private String addr;
    private String addrDetail;
    private String mobileNo;

    /* tb_bill 에서 가져온다 */
    private BigDecimal totalAmt;
    private Date dueDt;
    private BigDecimal useTon;
    private String amtText;         // 금액에 '원' 을 연결한 값
    private String dueDtText;       // 화면에 찍을 납부 마감일. SQL 에서 만든다
    private String sendDtText;      // 화면에 찍을 발송 일시

    /* 목록 화면 조회 조건 */
    private String searchCustNm;
    private String searchSendStatCd;

    /*
     * 정렬 칸과 차례. 화면에서 넘어온 값을 매퍼에서 ${} 로 그대로 넣는다.
     * TODO 점검 지적 사항 — SQL 삽입 위험. 2019년 감리에서도 같은 지적을 받았다.
     */
    private String sortColumn = "b.cust_no";
    private String sortOrder = "ASC";

    public String getBillYm() { return billYm; }
    public void setBillYm(String billYm) { this.billYm = billYm; }
    public String getCustNo() { return custNo; }
    public void setCustNo(String custNo) { this.custNo = custNo; }
    public String getPdfPath() { return pdfPath; }
    public void setPdfPath(String pdfPath) { this.pdfPath = pdfPath; }
    public String getSignValue() { return signValue; }
    public void setSignValue(String signValue) { this.signValue = signValue; }
    public String getSendTypeCd() { return sendTypeCd; }
    public void setSendTypeCd(String sendTypeCd) { this.sendTypeCd = sendTypeCd; }
    public Date getSendDt() { return sendDt; }
    public void setSendDt(Date sendDt) { this.sendDt = sendDt; }
    public String getSendStatCd() { return sendStatCd; }
    public void setSendStatCd(String sendStatCd) { this.sendStatCd = sendStatCd; }

    public String getCustNm() { return custNm; }
    public void setCustNm(String custNm) { this.custNm = custNm; }
    public String getAddr() { return addr; }
    public void setAddr(String addr) { this.addr = addr; }
    public String getAddrDetail() { return addrDetail; }
    public void setAddrDetail(String addrDetail) { this.addrDetail = addrDetail; }
    public String getMobileNo() { return mobileNo; }
    public void setMobileNo(String mobileNo) { this.mobileNo = mobileNo; }

    public BigDecimal getTotalAmt() { return totalAmt; }
    public void setTotalAmt(BigDecimal totalAmt) { this.totalAmt = totalAmt; }
    public Date getDueDt() { return dueDt; }
    public void setDueDt(Date dueDt) { this.dueDt = dueDt; }
    public BigDecimal getUseTon() { return useTon; }
    public void setUseTon(BigDecimal useTon) { this.useTon = useTon; }
    public String getAmtText() { return amtText; }
    public void setAmtText(String amtText) { this.amtText = amtText; }
    public String getDueDtText() { return dueDtText; }
    public void setDueDtText(String dueDtText) { this.dueDtText = dueDtText; }
    public String getSendDtText() { return sendDtText; }
    public void setSendDtText(String sendDtText) { this.sendDtText = sendDtText; }

    public String getSearchCustNm() { return searchCustNm; }
    public void setSearchCustNm(String searchCustNm) { this.searchCustNm = searchCustNm; }
    public String getSearchSendStatCd() { return searchSendStatCd; }
    public void setSearchSendStatCd(String searchSendStatCd) { this.searchSendStatCd = searchSendStatCd; }

    public String getSortColumn() { return sortColumn; }
    public void setSortColumn(String sortColumn) { this.sortColumn = sortColumn; }
    public String getSortOrder() { return sortOrder; }
    public void setSortOrder(String sortOrder) { this.sortOrder = sortOrder; }
}
