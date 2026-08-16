package kr.go.waterbill.cust;

import kr.go.waterbill.common.Paging;

/**
 * 수용가 목록 검색 조건.
 *
 * 이름·주소·급수구역으로 찾는다. 쪽 나누기는 common.Paging 을 그대로 쓴다.
 */
public class CustSearchVO extends Paging {

    private String custNm;
    private String addr;
    private String areaCd;
    private String useYn = "Y";

    /**
     * 화면의 표 머리를 눌러 정렬할 때 넘어오는 컬럼 이름이다.
     * 값을 검사하지 않고 SQL 에 그대로 넣는다. cust-mapper.xml 을 함께 볼 것.
     */
    // TODO 점검 지적 사항 - 화면에서 온 정렬 컬럼을 그대로 SQL 에 넣는다. 13장에서 고친다.
    private String sortCol = "cust_no";

    public String getCustNm() { return custNm; }
    public void setCustNm(String custNm) { this.custNm = custNm; }
    public String getAddr() { return addr; }
    public void setAddr(String addr) { this.addr = addr; }
    public String getAreaCd() { return areaCd; }
    public void setAreaCd(String areaCd) { this.areaCd = areaCd; }
    public String getUseYn() { return useYn; }
    public void setUseYn(String useYn) { this.useYn = useYn; }
    public String getSortCol() { return sortCol; }
    public void setSortCol(String sortCol) { this.sortCol = sortCol; }
}
