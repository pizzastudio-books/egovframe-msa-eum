package kr.go.waterbill.meter;

import java.math.BigDecimal;
import java.util.Date;

/** 계량기. 수용가 하나에 계량기 하나가 기준인데 공동주택은 여럿인 부분이 있다. */
public class MeterVO {

    private String meterNo;
    private String custNo;
    private int caliber;
    private Date installDt;
    private Date removeDt;
    private BigDecimal lastIdx;
    private String useYn;

    /** tb_cust 에서 조인 */
    private String custNm;
    private String areaCd;
    private String areaNm;
    private String addr;

    /** 화면에 그대로 뿌리는 문자열 */
    private String installDtStr;
    private String removeDtStr;
    /** 설치한 지 몇 해 지났나. 8년이 넘으면 교체 대상이다 */
    private int usedYear;

    public String getMeterNo() { return meterNo; }
    public void setMeterNo(String meterNo) { this.meterNo = meterNo; }
    public String getCustNo() { return custNo; }
    public void setCustNo(String custNo) { this.custNo = custNo; }
    public int getCaliber() { return caliber; }
    public void setCaliber(int caliber) { this.caliber = caliber; }
    public Date getInstallDt() { return installDt; }
    public void setInstallDt(Date installDt) { this.installDt = installDt; }
    public Date getRemoveDt() { return removeDt; }
    public void setRemoveDt(Date removeDt) { this.removeDt = removeDt; }
    public BigDecimal getLastIdx() { return lastIdx; }
    public void setLastIdx(BigDecimal lastIdx) { this.lastIdx = lastIdx; }
    public String getUseYn() { return useYn; }
    public void setUseYn(String useYn) { this.useYn = useYn; }
    public String getCustNm() { return custNm; }
    public void setCustNm(String custNm) { this.custNm = custNm; }
    public String getAreaCd() { return areaCd; }
    public void setAreaCd(String areaCd) { this.areaCd = areaCd; }
    public String getAreaNm() { return areaNm; }
    public void setAreaNm(String areaNm) { this.areaNm = areaNm; }
    public String getAddr() { return addr; }
    public void setAddr(String addr) { this.addr = addr; }
    public String getInstallDtStr() { return installDtStr; }
    public void setInstallDtStr(String installDtStr) { this.installDtStr = installDtStr; }
    public String getRemoveDtStr() { return removeDtStr; }
    public void setRemoveDtStr(String removeDtStr) { this.removeDtStr = removeDtStr; }
    public int getUsedYear() { return usedYear; }
    public void setUsedYear(int usedYear) { this.usedYear = usedYear; }
}
