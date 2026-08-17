package kr.go.waterbill.batch;

import java.net.InetAddress;
import java.util.Date;
import java.util.List;

import javax.annotation.Resource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

/**
 * 배치 시작·끝·건수를 남긴다.
 *
 * 11.5 절 전에는 이 객체 안의 맵과 목록에 남겼다. 프로세스가 하나일 때 만든 방식이라
 * 파드가 2 개가 되자 화면을 받은 쪽의 이력만 보였다. 배치를 크론잡으로 분리한 뒤에는
 * 배치를 실행한 파드가 끝나면서 사라져 아무 데도 안 남았다.
 *
 * 지금은 tb_batch_log 에 남긴다. 파드가 몇 개여도 데이터베이스는 하나다.
 *
 * 같은 대상을 두 번 실행하는 것은 uk_batch_log_done 이 막는다. 앞 회차가 실패로
 * 끝난 대상만 다음 회차를 허용한다.
 */
@Service
public class BatchLogService {

    private static final Logger log = LoggerFactory.getLogger(BatchLogService.class);

    @Resource
    private BatchLogMapper batchLogMapper;

    /**
     * 이력 행을 넣고 돌려준다.
     *
     * 같은 대상이 이미 실행 중이거나 성공으로 끝났으면 {@link AlreadyRunException} 이 난다.
     * 부르는 쪽이 이 예외를 받아 그대로 끝낸다.
     */
    public BatchLogVO start(String batchId, String batchNm, String targetYm, String runBy) {
        BatchLogVO batchLog = new BatchLogVO();
        batchLog.setBatchId(batchId);
        batchLog.setBatchNm(batchNm);
        batchLog.setTargetYm(targetYm);
        batchLog.setRunBy(runBy);
        batchLog.setRunHost(hostName());
        batchLog.setRunSeq(batchLogMapper.selectNextRunSeq(batchId, targetYm));
        batchLog.setStartDt(new Date());
        batchLog.setResultCd(BatchLogVO.RESULT_RUN);

        try {
            batchLogMapper.insertStart(batchLog);
        } catch (DuplicateKeyException e) {
            log.warn("이미 실행 중이거나 끝난 대상이다 - {} 대상 {}", batchNm, targetYm);
            throw new AlreadyRunException(batchId, targetYm);
        }

        log.info("배치 시작 - {} 대상 {} 회차 {} 실행자 {} 파드 {}",
                new Object[] { batchNm, targetYm, Integer.valueOf(batchLog.getRunSeq()),
                               runBy, batchLog.getRunHost() });
        return batchLog;
    }

    public void success(BatchLogVO batchLog, int procCnt) {
        success(batchLog, procCnt, 0);
    }

    public void success(BatchLogVO batchLog, int procCnt, int failCnt) {
        batchLog.setEndDt(new Date());
        batchLog.setProcCnt(procCnt);
        batchLog.setFailCnt(failCnt);
        batchLog.setResultCd(BatchLogVO.RESULT_OK);
        batchLog.setMessage("처리 건수 " + procCnt + " 실패 건수 " + failCnt);
        batchLogMapper.updateEnd(batchLog);

        log.info("배치 종료 - {} 대상 {} 건수 {} 실패 {} 소요 {}초",
                new Object[] { batchLog.getBatchNm(), batchLog.getTargetYm(),
                               Integer.valueOf(procCnt), Integer.valueOf(failCnt),
                               Long.valueOf(batchLog.getElapsedSec()) });
    }

    public void fail(BatchLogVO batchLog, String message) {
        batchLog.setEndDt(new Date());
        batchLog.setResultCd(BatchLogVO.RESULT_ERR);
        batchLog.setMessage(message);
        batchLogMapper.updateEnd(batchLog);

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
        batchLog.setRunHost(hostName());
        batchLog.setRunSeq(batchLogMapper.selectNextRunSeq(batchId, targetYm));
        batchLog.setStartDt(new Date());
        batchLog.setEndDt(new Date());
        batchLog.setResultCd(BatchLogVO.RESULT_SKIP);
        batchLog.setMessage(message);
        batchLogMapper.insertSkip(batchLog);

        log.warn("배치 건너뜀 - {} 대상 {} 사유 {}",
                new Object[] { batchNm, targetYm, message });
    }

    /** 최근에 실행한 것이 위로 오게 돌려준다. */
    public List<BatchLogVO> getHistory() {
        return batchLogMapper.selectHistory();
    }

    /** 배치별 마지막 실행 결과. 재실행 화면 위쪽 표에 쓴다. */
    public List<BatchLogVO> getLastList() {
        return batchLogMapper.selectLastList();
    }

    private String hostName() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "unknown";
        }
    }

    /** 같은 대상이 이미 실행 중이거나 성공으로 끝났을 때 난다. */
    public static class AlreadyRunException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        public AlreadyRunException(String batchId, String targetYm) {
            super("이미 실행 중이거나 끝난 대상입니다: " + batchId + " " + targetYm);
        }
    }
}
