package kr.go.waterbill.batch;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 배치 실행 이력. 11.5절에서 넣었다.
 *
 * 그 전까지는 BatchLogService 안의 맵이 이 일을 했다. 파드가 2개가 되고 배치가
 * 크론잡으로 나가면서 프로세스 안에 두는 방식이 못 쓰게 됐다.
 */
@Mapper
public interface BatchLogMapper {

    void insertStart(BatchLogVO batchLog);

    void updateEnd(BatchLogVO batchLog);

    void insertSkip(BatchLogVO batchLog);

    int selectNextRunSeq(@Param("batchId") String batchId,
                         @Param("targetYm") String targetYm);

    List<BatchLogVO> selectHistory();

    List<BatchLogVO> selectLastList();
}
