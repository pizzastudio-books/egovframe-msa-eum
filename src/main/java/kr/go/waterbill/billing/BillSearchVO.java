package kr.go.waterbill.billing;

/**
 * 부과 목록 검색 조건.
 *
 * sortColumn 은 화면에서 넘어온 값을 그대로 ORDER BY 에 넣는다. 2015년에 담당자가
 * 정렬 기준을 바꿔 달라고 해서 급하게 만든 뒤로 그대로다.
 */
public class BillSearchVO {

    private String billYm;
    private String areaCd;
    private String custNo;
    private String custNm;
    private String payStatCd;

    /** 화면에서 넘어온 정렬 컬럼. 기본값은 수용가번호다. */
    private String sortColumn = "b.cust_no";

    public String getBillYm() { return billYm; }
    public void setBillYm(String billYm) { this.billYm = billYm; }
    public String getAreaCd() { return areaCd; }
    public void setAreaCd(String areaCd) { this.areaCd = areaCd; }
    public String getCustNo() { return custNo; }
    public void setCustNo(String custNo) { this.custNo = custNo; }
    public String getCustNm() { return custNm; }
    public void setCustNm(String custNm) { this.custNm = custNm; }
    public String getPayStatCd() { return payStatCd; }
    public void setPayStatCd(String payStatCd) { this.payStatCd = payStatCd; }

    public String getSortColumn() { return sortColumn; }

    public void setSortColumn(String sortColumn) {
        // TODO 점검 지적 사항
        // 화면에서 넘어온 값을 걸러 내지 않고 그대로 담는다. 매퍼에서 ${} 로 들어간다.
        if (sortColumn == null || sortColumn.trim().length() == 0) {
            return;
        }
        this.sortColumn = sortColumn;
    }
}
