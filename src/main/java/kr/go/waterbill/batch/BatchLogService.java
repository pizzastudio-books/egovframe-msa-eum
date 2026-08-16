package kr.go.waterbill.batch;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 배치 시작·끝·건수를 남긴다.
 *
 * 남기는 곳이 2군데다. 하나는 파일 로그(/var/log/waterbill/waterbill.log)이고,
 * 다른 하나는 이 객체 안의 맵과 목록이다. 재실행 화면이 그 맵을 읽어 표를 그린다.
 *
 * 프로세스가 하나일 때 만든 방식이다. 프로세스가 2개가 되면 화면을 받은 쪽의 이력만
 * 보이고, 배치를 실행한 쪽의 이력은 안 보인다. 10장과 11장에서 이 문제를 다룬다.
 */
@Service
public class BatchLogService {

    private static final Logger log = LoggerFactory.getLogger(BatchLogService.class);

    /** 이력을 몇 건까지 들고 있을지. 넘으면 오래된 것부터 버린다. */
    private static final int MAX_HISTORY = 50;

    private final List<BatchLogVO> history = new ArrayList<BatchLogVO>();
    private final Map<String, BatchLogVO> lastMap = new LinkedHashMap<String, BatchLogVO>();

    public BatchLogVO start(String batchId, String batchNm, String targetYm, String runBy) {
        BatchLogVO batchLog = new BatchLogVO();
        batchLog.setBatchId(batchId);
        batchLog.setBatchNm(batchNm);
        batchLog.setTargetYm(targetYm);
        batchLog.setRunBy(runBy);
        batchLog.setStartDt(new Date());
        batchLog.setResultCd(BatchLogVO.RESULT_RUN);

        log.info("배치 시작 - {} 대상 {} 실행자 {}", batchNm, targetYm, runBy);
        add(batchLog);
        return batchLog;
    }

    public void success(BatchLogVO batchLog, int procCnt) {
        batchLog.setEndDt(new Date());
        batchLog.setProcCnt(procCnt);
        batchLog.setResultCd(BatchLogVO.RESULT_OK);
        batchLog.setMessage("처리 건수 " + procCnt);

        log.info("배치 종료 - {} 대상 {} 건수 {} 소요 {}초",
                new Object[] { batchLog.getBatchNm(), batchLog.getTargetYm(),
                               Integer.valueOf(procCnt), Long.valueOf(batchLog.getElapsedSec()) });
    }

    public void fail(BatchLogVO batchLog, String message) {
        batchLog.setEndDt(new Date());
        batchLog.setResultCd(BatchLogVO.RESULT_ERR);
        batchLog.setMessage(message);

        log.error("배치 실패 - {} 대상 {} 사유 {}",
                new Object[] { batchLog.getBatchNm(), batchLog.getTargetYm(), message });
    }

    /**
     * 앞 단계가 안 끝나 그냥 넘어간 경우.
     * 실패가 아니므로 다음 배치는 예정대로 실행된다.
     */
    public void skip(String batchId, String batchNm, String targetYm, String runBy, String message) {
        BatchLogVO batchLog = new BatchLogVO();
        batchLog.setBatchId(batchId);
        batchLog.setBatchNm(batchNm);
        batchLog.setTargetYm(targetYm);
        batchLog.setRunBy(runBy);
        batchLog.setStartDt(new Date());
        batchLog.setEndDt(new Date());
        batchLog.setResultCd(BatchLogVO.RESULT_SKIP);
        batchLog.setMessage(message);

        log.warn("배치 건너뜀 - {} 대상 {} 사유 {}",
                new Object[] { batchNm, targetYm, message });
        add(batchLog);
    }

    /** 최근에 실행한 것이 위로 오게 뒤집어 돌려준다. */
    public List<BatchLogVO> getHistory() {
        List<BatchLogVO> copy = new ArrayList<BatchLogVO>(history);
        Collections.reverse(copy);
        return copy;
    }

    /** 배치별 마지막 실행 결과. 재실행 화면 위쪽 표에 쓴다. */
    public List<BatchLogVO> getLastList() {
        return new ArrayList<BatchLogVO>(lastMap.values());
    }

    private void add(BatchLogVO batchLog) {
        history.add(batchLog);
        if (history.size() > MAX_HISTORY) {
            history.remove(0);
        }
        lastMap.put(batchLog.getBatchId(), batchLog);
    }
}
