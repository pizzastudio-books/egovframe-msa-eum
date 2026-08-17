package kr.go.waterbill.batch;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 배치 실행 이력 한 건.
 *
 * 테이블이 없다. 프로세스 안 메모리에만 담긴다. 톰캣을 다시 실행하면 사라진다.
 * 화면에 뿌릴 때 쓰라고 날짜를 문자열로 돌려주는 메서드를 같이 두었다.
 */
public class BatchLogVO {

    /** 실행 중 */
    public static final String RESULT_RUN = "RUN";
    /** 정상 종료 */
    public static final String RESULT_OK = "OK";
    /** 실패 */
    public static final String RESULT_ERR = "ERR";
    /** 앞 단계가 안 끝나 처리하지 않음 */
    public static final String RESULT_SKIP = "SKIP";

    private String batchId;
    private String batchNm;
    private String targetYm;
    private String runBy;
    private Date startDt;
    private Date endDt;
    private int procCnt;
    private String resultCd = RESULT_RUN;
    private String message;

    /** 회차. 11.5절에서 넣었다. 실패로 끝난 대상만 회차가 올라간다. */
    private int runSeq = 1;

    /** 실행한 파드 이름. 크론잡 파드인지 웹 파드인지 여기서 갈린다. */
    private String runHost;

    /** 실패 건수. 11.5절의 집계에 쓴다. */
    private int failCnt;

    public int getRunSeq() { return runSeq; }
    public void setRunSeq(int runSeq) { this.runSeq = runSeq; }

    public String getRunHost() { return runHost; }
    public void setRunHost(String runHost) { this.runHost = runHost; }

    public int getFailCnt() { return failCnt; }
    public void setFailCnt(int failCnt) { this.failCnt = failCnt; }

    public String getResultNm() {
        if (RESULT_OK.equals(resultCd)) {
            return "정상";
        }
        if (RESULT_ERR.equals(resultCd)) {
            return "실패";
        }
        if (RESULT_SKIP.equals(resultCd)) {
            return "건너뜀";
        }
        return "실행 중";
    }

    public String getStartDtText() {
        return format(startDt);
    }

    public String getEndDtText() {
        return format(endDt);
    }

    /** 걸린 시간(초). 아직 안 끝났으면 0 이다. */
    public long getElapsedSec() {
        if (startDt == null || endDt == null) {
            return 0;
        }
        return (endDt.getTime() - startDt.getTime()) / 1000L;
    }

    private String format(Date dt) {
        if (dt == null) {
            return "";
        }
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(dt);
    }

    public String getBatchId() { return batchId; }
    public void setBatchId(String batchId) { this.batchId = batchId; }
    public String getBatchNm() { return batchNm; }
    public void setBatchNm(String batchNm) { this.batchNm = batchNm; }
    public String getTargetYm() { return targetYm; }
    public void setTargetYm(String targetYm) { this.targetYm = targetYm; }
    public String getRunBy() { return runBy; }
    public void setRunBy(String runBy) { this.runBy = runBy; }
    public Date getStartDt() { return startDt; }
    public void setStartDt(Date startDt) { this.startDt = startDt; }
    public Date getEndDt() { return endDt; }
    public void setEndDt(Date endDt) { this.endDt = endDt; }
    public int getProcCnt() { return procCnt; }
    public void setProcCnt(int procCnt) { this.procCnt = procCnt; }
    public String getResultCd() { return resultCd; }
    public void setResultCd(String resultCd) { this.resultCd = resultCd; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
