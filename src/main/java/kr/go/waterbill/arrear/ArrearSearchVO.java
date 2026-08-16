package kr.go.waterbill.arrear;

import kr.go.waterbill.common.Paging;

/** 미납 목록과 독촉 대상 조회 조건. */
public class ArrearSearchVO extends Paging {

    private String custNo;
    private String custNm;
    private String areaCd;
    private String fromYm;
    private String toYm;
    private String statCd;
    private String noticeCd;
    private Integer overMonthFrom;
    private String sendYn;

    public String getCustNo() { return custNo; }
    public void setCustNo(String custNo) { this.custNo = custNo; }
    public String getCustNm() { return custNm; }
    public void setCustNm(String custNm) { this.custNm = custNm; }
    public String getAreaCd() { return areaCd; }
    public void setAreaCd(String areaCd) { this.areaCd = areaCd; }
    public String getFromYm() { return fromYm; }
    public void setFromYm(String fromYm) { this.fromYm = fromYm; }
    public String getToYm() { return toYm; }
    public void setToYm(String toYm) { this.toYm = toYm; }
    public String getStatCd() { return statCd; }
    public void setStatCd(String statCd) { this.statCd = statCd; }
    public String getNoticeCd() { return noticeCd; }
    public void setNoticeCd(String noticeCd) { this.noticeCd = noticeCd; }
    public Integer getOverMonthFrom() { return overMonthFrom; }
    public void setOverMonthFrom(Integer overMonthFrom) { this.overMonthFrom = overMonthFrom; }
    public String getSendYn() { return sendYn; }
    public void setSendYn(String sendYn) { this.sendYn = sendYn; }
}
