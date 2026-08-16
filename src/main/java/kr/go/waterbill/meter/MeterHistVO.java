package kr.go.waterbill.meter;

import java.math.BigDecimal;
import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 계량기 교체 이력.
 *
 * meter_no 가 교체한 뒤의 번호, old_meter_no 가 철거한 계량기 번호다.
 * 같은 번호를 그대로 쓰면서 기물만 바꾸는 경우도 있어서 두 값이 같을 때가 있다.
 */
public class MeterHistVO {

    private long histSeq;
    private String meterNo;
    private String oldMeterNo;
    /** 화면에서 yyyy-MM-dd 로 넘어온다 */
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date changeDt;
    private BigDecimal oldIdx;
    private BigDecimal newIdx;
    private String reasonCd;
    private String regId;

    /** 화면에서만 쓰는 값 */
    private String custNo;
    private int caliber;
    private String changeDtStr;
    private String reasonNm;

    public long getHistSeq() { return histSeq; }
    public void setHistSeq(long histSeq) { this.histSeq = histSeq; }
    public String getMeterNo() { return meterNo; }
    public void setMeterNo(String meterNo) { this.meterNo = meterNo; }
    public String getOldMeterNo() { return oldMeterNo; }
    public void setOldMeterNo(String oldMeterNo) { this.oldMeterNo = oldMeterNo; }
    public Date getChangeDt() { return changeDt; }
    public void setChangeDt(Date changeDt) { this.changeDt = changeDt; }
    public BigDecimal getOldIdx() { return oldIdx; }
    public void setOldIdx(BigDecimal oldIdx) { this.oldIdx = oldIdx; }
    public BigDecimal getNewIdx() { return newIdx; }
    public void setNewIdx(BigDecimal newIdx) { this.newIdx = newIdx; }
    public String getReasonCd() { return reasonCd; }
    public void setReasonCd(String reasonCd) { this.reasonCd = reasonCd; }
    public String getRegId() { return regId; }
    public void setRegId(String regId) { this.regId = regId; }
    public String getCustNo() { return custNo; }
    public void setCustNo(String custNo) { this.custNo = custNo; }
    public int getCaliber() { return caliber; }
    public void setCaliber(int caliber) { this.caliber = caliber; }
    public String getChangeDtStr() { return changeDtStr; }
    public void setChangeDtStr(String changeDtStr) { this.changeDtStr = changeDtStr; }
    public String getReasonNm() { return reasonNm; }
    public void setReasonNm(String reasonNm) { this.reasonNm = reasonNm; }
}
