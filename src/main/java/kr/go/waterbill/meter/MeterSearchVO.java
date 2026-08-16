package kr.go.waterbill.meter;

import kr.go.waterbill.common.Paging;

/** 계량기 목록 검색 조건. 쪽 나누기는 common.Paging 을 쓴다. */
public class MeterSearchVO extends Paging {

    private String meterNo;
    private String custNo;
    private String custNm;
    private String areaCd;
    private String useYn = "Y";
    /** 'Y' 면 설치한 지 8년이 넘은 것만 본다 */
    private String oldOnly;

    public String getMeterNo() { return meterNo; }
    public void setMeterNo(String meterNo) { this.meterNo = meterNo; }
    public String getCustNo() { return custNo; }
    public void setCustNo(String custNo) { this.custNo = custNo; }
    public String getCustNm() { return custNm; }
    public void setCustNm(String custNm) { this.custNm = custNm; }
    public String getAreaCd() { return areaCd; }
    public void setAreaCd(String areaCd) { this.areaCd = areaCd; }
    public String getUseYn() { return useYn; }
    public void setUseYn(String useYn) { this.useYn = useYn; }
    public String getOldOnly() { return oldOnly; }
    public void setOldOnly(String oldOnly) { this.oldOnly = oldOnly; }
}
