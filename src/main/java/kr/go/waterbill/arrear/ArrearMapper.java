package kr.go.waterbill.arrear;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 미납·가산금·독촉 매퍼. */
@Mapper
public interface ArrearMapper {

    List<ArrearVO> selectArrearList(ArrearSearchVO search);

    int selectArrearCount(ArrearSearchVO search);

    ArrearVO selectArrear(@Param("billYm") String billYm, @Param("custNo") String custNo);

    /** 수용가 한 사람의 미납 전부. 독촉 금액을 합칠 때 쓴다. */
    List<ArrearVO> selectArrearByCust(@Param("custNo") String custNo);

    /** 마감일이 지난 고지를 한 번에 미납으로 넣는다. 이미 있으면 금액만 고친다. */
    int mergeArrearFromBill(@Param("baseYm") String baseYm);

    /** 미납 한 건을 넣는다. 수납 취소로 되살릴 때 쓴다. */
    int mergeArrear(ArrearVO arrear);

    int updateArrearStat(@Param("billYm") String billYm,
                         @Param("custNo") String custNo,
                         @Param("statCd") String statCd);

    int updateArrearInterest(@Param("billYm") String billYm,
                             @Param("custNo") String custNo,
                             @Param("overMonth") int overMonth);

    /** 가산금 계산 대상. 마감일이 지났고 아직 정리되지 않은 미납이다. */
    List<ArrearVO> selectInterestTargetList(@Param("calcYm") String calcYm);

    int insertInterest(ArrearInterestVO interest);

    List<ArrearInterestVO> selectInterestList(@Param("billYm") String billYm,
                                              @Param("custNo") String custNo);

    int deleteInterest(@Param("billYm") String billYm, @Param("custNo") String custNo);

    /** 독촉 대상. 밀린 달 수가 조건을 넘은 수용가를 한 사람씩 묶어 온다. */
    List<ArrearNoticeVO> selectNoticeTargetList(ArrearSearchVO search);

    int insertNotice(ArrearNoticeVO notice);

    List<ArrearNoticeVO> selectNoticeList(ArrearSearchVO search);

    int selectNoticeCount(ArrearSearchVO search);

    ArrearNoticeVO selectNotice(@Param("noticeSeq") long noticeSeq);

    int updateNoticeSend(@Param("noticeSeq") long noticeSeq);
}
