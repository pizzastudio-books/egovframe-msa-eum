package kr.go.waterbill.notice;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import kr.go.waterbill.common.Paging;

@Mapper
public interface NoticeMapper {

    /** 고지서 발송 목록. 정렬 칸을 화면에서 받는다. */
    List<NoticeVO> selectList(@Param("cond") NoticeVO cond, @Param("paging") Paging paging);

    int selectListCount(@Param("cond") NoticeVO cond);

    NoticeVO selectOne(@Param("billYm") String billYm, @Param("custNo") String custNo);

    /** 고지서를 아직 만들지 않은 부과 건. 야간 배치가 이걸로 돈다. */
    List<NoticeVO> selectTargetList(@Param("billYm") String billYm);

    /** 발송하지 않은 건. 한 번에 가져오는 개수를 제한한다. */
    List<NoticeVO> selectNotSentList(@Param("billYm") String billYm,
                                     @Param("limitCnt") int limitCnt);

    List<NoticeItemVO> selectItemList(@Param("billYm") String billYm,
                                      @Param("custNo") String custNo);

    int mergeNotice(NoticeVO notice);

    int updatePdfPath(NoticeVO notice);

    int updateSignValue(NoticeVO notice);

    int updateSendResult(NoticeVO notice);
}
