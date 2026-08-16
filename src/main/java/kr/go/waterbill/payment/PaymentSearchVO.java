package kr.go.waterbill.payment;

import kr.go.waterbill.common.Paging;

/**
 * 수납 목록 조회 조건.
 *
 * sortColumn 과 sortOrder 는 화면 표 머리를 눌렀을 때 넘어오는 값이다.
 * 매퍼에서 문자열 치환으로 들어간다. 13장 점검 대응에서 다룬다.
 */
public class PaymentSearchVO extends Paging {

    private String billYm;
    private String custNo;
    private String custNm;
    private String payWayCd;
    private String fromDt;
    private String toDt;
    private String cancelYn;
    private String areaCd;
    private String sortColumn = "p.pay_dt";
    private String sortOrder = "DESC";

    public String getBillYm() { return billYm; }
    public void setBillYm(String billYm) { this.billYm = billYm; }
    public String getCustNo() { return custNo; }
    public void setCustNo(String custNo) { this.custNo = custNo; }
    public String getCustNm() { return custNm; }
    public void setCustNm(String custNm) { this.custNm = custNm; }
    public String getPayWayCd() { return payWayCd; }
    public void setPayWayCd(String payWayCd) { this.payWayCd = payWayCd; }
    public String getFromDt() { return fromDt; }
    public void setFromDt(String fromDt) { this.fromDt = fromDt; }
    public String getToDt() { return toDt; }
    public void setToDt(String toDt) { this.toDt = toDt; }
    public String getCancelYn() { return cancelYn; }
    public void setCancelYn(String cancelYn) { this.cancelYn = cancelYn; }
    public String getAreaCd() { return areaCd; }
    public void setAreaCd(String areaCd) { this.areaCd = areaCd; }
    public String getSortColumn() { return sortColumn; }
    public void setSortColumn(String sortColumn) { this.sortColumn = sortColumn; }
    public String getSortOrder() { return sortOrder; }
    public void setSortOrder(String sortOrder) { this.sortOrder = sortOrder; }
}
