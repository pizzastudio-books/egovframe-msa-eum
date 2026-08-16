package kr.go.waterbill.reading;

import kr.go.waterbill.common.Paging;

/**
 * 검침 목록 화면의 검색 조건. 쪽 번호 처리는 common 의 Paging 을 물려받는다.
 */
public class ReadingSearchVO extends Paging {

    private String readYm;
    private String areaCd;
    private String custNo;
    private String custNm;
    private String readTypeCd;
    private String errorYn;         // 'Y' 면 이상 검침만 본다
    private String doneYn;          // 'N' 이면 검침이 안 들어온 수용가만 본다

    /**
     * 목록 정렬 컬럼. 화면의 표 머리를 누르면 그 컬럼 이름이 그대로 넘어온다.
     * 매퍼에서 ${sortColumn} 으로 들어간다.
     */
    // TODO 점검 지적 사항 — 화면에서 온 값을 검사 없이 SQL 에 넣는다
    private String sortColumn;

    public String getReadYm() { return readYm; }
    public void setReadYm(String readYm) { this.readYm = readYm; }
    public String getAreaCd() { return areaCd; }
    public void setAreaCd(String areaCd) { this.areaCd = areaCd; }
    public String getCustNo() { return custNo; }
    public void setCustNo(String custNo) { this.custNo = custNo; }
    public String getCustNm() { return custNm; }
    public void setCustNm(String custNm) { this.custNm = custNm; }
    public String getReadTypeCd() { return readTypeCd; }
    public void setReadTypeCd(String readTypeCd) { this.readTypeCd = readTypeCd; }
    public String getErrorYn() { return errorYn; }
    public void setErrorYn(String errorYn) { this.errorYn = errorYn; }
    public String getDoneYn() { return doneYn; }
    public void setDoneYn(String doneYn) { this.doneYn = doneYn; }
    public String getSortColumn() { return sortColumn; }
    public void setSortColumn(String sortColumn) { this.sortColumn = sortColumn; }
}
