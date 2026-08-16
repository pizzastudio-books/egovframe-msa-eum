package kr.go.waterbill.reading;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 검침 계획과 마감. tb_reading_plan 이다.
 *
 * 구역 하나에 연월 하나가 행 하나다. 그 구역의 검침이 전부 들어오면 close_yn 이 'Y' 가 되고,
 * 그때부터 요금 산정이 돈다.
 */
public class ReadingPlanVO {

    private String planYm;
    private String areaCd;
    private Date planDt;            // 검침 예정일
    private String readerId;
    private int targetCnt;          // 그 구역의 검침 대상 수용가 수
    private int doneCnt;            // 검침이 들어온 수
    private String closeYn;
    private Date closeDt;

    // 조인해 온 값
    private String areaNm;
    private String readerNm;

    /** 진행률(퍼센트). 화면 막대에 쓴다. */
    public int getDoneRate() {
        if (targetCnt == 0) {
            return 0;
        }
        return doneCnt * 100 / targetCnt;
    }

    public boolean isClosed() {
        return "Y".equals(closeYn);
    }

    /** 화면에 찍을 예정일. JSP 에서 JSTL core 만 써서 여기에서 만든다. */
    public String getPlanDtText() {
        if (planDt == null) {
            return "";
        }
        return new SimpleDateFormat("yyyy-MM-dd").format(planDt);
    }

    public String getCloseDtText() {
        if (closeDt == null) {
            return "";
        }
        return new SimpleDateFormat("yyyy-MM-dd HH:mm").format(closeDt);
    }

    public String getPlanYm() { return planYm; }
    public void setPlanYm(String planYm) { this.planYm = planYm; }
    public String getAreaCd() { return areaCd; }
    public void setAreaCd(String areaCd) { this.areaCd = areaCd; }
    public Date getPlanDt() { return planDt; }
    public void setPlanDt(Date planDt) { this.planDt = planDt; }
    public String getReaderId() { return readerId; }
    public void setReaderId(String readerId) { this.readerId = readerId; }
    public int getTargetCnt() { return targetCnt; }
    public void setTargetCnt(int targetCnt) { this.targetCnt = targetCnt; }
    public int getDoneCnt() { return doneCnt; }
    public void setDoneCnt(int doneCnt) { this.doneCnt = doneCnt; }
    public String getCloseYn() { return closeYn; }
    public void setCloseYn(String closeYn) { this.closeYn = closeYn; }
    public Date getCloseDt() { return closeDt; }
    public void setCloseDt(Date closeDt) { this.closeDt = closeDt; }
    public String getAreaNm() { return areaNm; }
    public void setAreaNm(String areaNm) { this.areaNm = areaNm; }
    public String getReaderNm() { return readerNm; }
    public void setReaderNm(String readerNm) { this.readerNm = readerNm; }
}
