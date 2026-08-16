package kr.go.waterbill.reading;

import java.math.BigDecimal;

/**
 * 이상 검침. tb_reading_error 다.
 *
 * 검침이 들어올 때마다 지난 6개월 평균과 비교해 이상이면 여기에 남긴다.
 * 담당자가 확인하면 confirm_yn 이 'Y' 가 된다. 확인하지 않아도 요금 산정은 돈다.
 */
public class ReadingErrorVO {

    private String readYm;
    private String custNo;
    private String errorCd;         // ReadingService 의 상수를 본다
    private BigDecimal prevAvg;     // 지난 6개월 평균 사용량
    private BigDecimal currTon;     // 이번 달 사용량
    private String confirmYn;
    private String confirmId;

    // 조인해 온 값
    private String custNm;
    private String areaCd;
    private String areaNm;
    private String errorNm;
    private String tel;

    public String getReadYm() { return readYm; }
    public void setReadYm(String readYm) { this.readYm = readYm; }
    public String getCustNo() { return custNo; }
    public void setCustNo(String custNo) { this.custNo = custNo; }
    public String getErrorCd() { return errorCd; }
    public void setErrorCd(String errorCd) { this.errorCd = errorCd; }
    public BigDecimal getPrevAvg() { return prevAvg; }
    public void setPrevAvg(BigDecimal prevAvg) { this.prevAvg = prevAvg; }
    public BigDecimal getCurrTon() { return currTon; }
    public void setCurrTon(BigDecimal currTon) { this.currTon = currTon; }
    public String getConfirmYn() { return confirmYn; }
    public void setConfirmYn(String confirmYn) { this.confirmYn = confirmYn; }
    public String getConfirmId() { return confirmId; }
    public void setConfirmId(String confirmId) { this.confirmId = confirmId; }
    public String getCustNm() { return custNm; }
    public void setCustNm(String custNm) { this.custNm = custNm; }
    public String getAreaCd() { return areaCd; }
    public void setAreaCd(String areaCd) { this.areaCd = areaCd; }
    public String getAreaNm() { return areaNm; }
    public void setAreaNm(String areaNm) { this.areaNm = areaNm; }
    public String getErrorNm() { return errorNm; }
    public void setErrorNm(String errorNm) { this.errorNm = errorNm; }
    public String getTel() { return tel; }
    public void setTel(String tel) { this.tel = tel; }
}
