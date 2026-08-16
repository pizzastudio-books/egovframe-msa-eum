package kr.go.waterbill.payment;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 자동이체 청구와 결과 매퍼. */
@Mapper
public interface AutoDebitMapper {

    /** 청구 대상. 자동이체를 신청한 수용가 중 이번 달이 미납인 건이다. */
    List<AutoDebitVO> selectDebitTargetList(@Param("billYm") String billYm);

    int insertRequest(AutoDebitReqVO req);

    AutoDebitReqVO selectRequest(@Param("reqSeq") long reqSeq);

    List<AutoDebitReqVO> selectRequestList(@Param("billYm") String billYm);

    int updateRequestSend(@Param("reqSeq") long reqSeq);

    int insertResult(AutoDebitResVO res);

    List<AutoDebitResVO> selectResultList(@Param("reqSeq") long reqSeq);

    int selectResultCount(@Param("reqSeq") long reqSeq, @Param("resCd") String resCd);
}
