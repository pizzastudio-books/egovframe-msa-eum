package kr.go.waterbill.reading;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 검침 실적 한 건. tb_reading 이다.
 *
 * 뒤쪽 조회 필드(수용가 이름·구역 이름·사진 개수)는 목록 화면에서 쓰려고 조인해 온 것이다.
 * 화면마다 필요한 값이 달라 필드가 계속 늘었다.
 */
public class ReadingVO {

    private String readYm;          // 검침 연월 (YYYYMM)
    private String custNo;
    private String meterNo;
    private Date readDt;            // 검침한 날
    private BigDecimal prevIdx;     // 지난달 지침
    private BigDecimal currIdx;     // 이번 달 지침
    private BigDecimal useTon;      // curr_idx - prev_idx. 계량기를 교체한 달은 계산이 다르다
    private String readTypeCd;      // 10 정상 · 20 추정 · 30 불능
    private String readerId;
    private Date regDt;

    // 조인해 온 값. tb_reading 에는 없다
    private String custNm;
    private String areaCd;
    private String areaNm;
    private String addr;
    private String useTypeCd;
    private String readTypeNm;
    private int photoCnt;
    private String errorCd;         // 이상 검침이 있으면 그 코드

    /** 화면에 찍을 검침일. JSP 에서 JSTL core 만 써서 여기에서 만든다. */
    public String getReadDtText() {
        if (readDt == null) {
            return "";
        }
        return new SimpleDateFormat("yyyy-MM-dd").format(readDt);
    }

    /** 폼의 date 입력칸에 넣을 값 */
    public String getReadDtValue() {
        if (readDt == null) {
            return new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        }
        return new SimpleDateFormat("yyyy-MM-dd").format(readDt);
    }

    public String getReadYm() { return readYm; }
    public void setReadYm(String readYm) { this.readYm = readYm; }
    public String getCustNo() { return custNo; }
    public void setCustNo(String custNo) { this.custNo = custNo; }
    public String getMeterNo() { return meterNo; }
    public void setMeterNo(String meterNo) { this.meterNo = meterNo; }
    public Date getReadDt() { return readDt; }
    public void setReadDt(Date readDt) { this.readDt = readDt; }
    public BigDecimal getPrevIdx() { return prevIdx; }
    public void setPrevIdx(BigDecimal prevIdx) { this.prevIdx = prevIdx; }
    public BigDecimal getCurrIdx() { return currIdx; }
    public void setCurrIdx(BigDecimal currIdx) { this.currIdx = currIdx; }
    public BigDecimal getUseTon() { return useTon; }
    public void setUseTon(BigDecimal useTon) { this.useTon = useTon; }
    public String getReadTypeCd() { return readTypeCd; }
    public void setReadTypeCd(String readTypeCd) { this.readTypeCd = readTypeCd; }
    public String getReaderId() { return readerId; }
    public void setReaderId(String readerId) { this.readerId = readerId; }
    public Date getRegDt() { return regDt; }
    public void setRegDt(Date regDt) { this.regDt = regDt; }
    public String getCustNm() { return custNm; }
    public void setCustNm(String custNm) { this.custNm = custNm; }
    public String getAreaCd() { return areaCd; }
    public void setAreaCd(String areaCd) { this.areaCd = areaCd; }
    public String getAreaNm() { return areaNm; }
    public void setAreaNm(String areaNm) { this.areaNm = areaNm; }
    public String getAddr() { return addr; }
    public void setAddr(String addr) { this.addr = addr; }
    public String getUseTypeCd() { return useTypeCd; }
    public void setUseTypeCd(String useTypeCd) { this.useTypeCd = useTypeCd; }
    public String getReadTypeNm() { return readTypeNm; }
    public void setReadTypeNm(String readTypeNm) { this.readTypeNm = readTypeNm; }
    public int getPhotoCnt() { return photoCnt; }
    public void setPhotoCnt(int photoCnt) { this.photoCnt = photoCnt; }
    public String getErrorCd() { return errorCd; }
    public void setErrorCd(String errorCd) { this.errorCd = errorCd; }
}
