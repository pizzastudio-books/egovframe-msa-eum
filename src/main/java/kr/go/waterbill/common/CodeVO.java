package kr.go.waterbill.common;

/** 공통코드. 거의 모든 화면이 이걸 조인해서 이름을 가져온다. */
public class CodeVO {

    private String grpCd;
    private String cd;
    private String cdNm;
    private int sortNo;
    private String useYn;

    public String getGrpCd() { return grpCd; }
    public void setGrpCd(String grpCd) { this.grpCd = grpCd; }
    public String getCd() { return cd; }
    public void setCd(String cd) { this.cd = cd; }
    public String getCdNm() { return cdNm; }
    public void setCdNm(String cdNm) { this.cdNm = cdNm; }
    public int getSortNo() { return sortNo; }
    public void setSortNo(int sortNo) { this.sortNo = sortNo; }
    public String getUseYn() { return useYn; }
    public void setUseYn(String useYn) { this.useYn = useYn; }
}
