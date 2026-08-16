package kr.go.waterbill.reading;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 계량기 교체 이력 한 건. tb_meter_hist 다.
 *
 * 교체한 달은 사용량 계산이 달라진다. 교체 전 계량기의 마지막 지침(old_idx)까지가 앞의 사용량이고,
 * 새 계량기의 최초 지침(new_idx)부터가 뒤의 사용량이다.
 */
public class MeterChangeVO {

    private long histSeq;
    private String meterNo;         // 새로 단 계량기
    private String oldMeterNo;      // 교체 전 계량기
    private Date changeDt;
    private BigDecimal oldIdx;      // 교체 전 계량기의 마지막 지침
    private BigDecimal newIdx;      // 새 계량기의 최초 지침
    private String reasonCd;
    private String regId;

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
}
