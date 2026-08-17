package kr.go.waterbill.check;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 정합성 대조. 19.5절.
 *
 * 대조 다섯 가지를 각각 조회 하나로 만든다. 유예 시간 안에 든 건은 제외한다.
 * 사건이 브로커를 지나 처리되는 데 몇 초가 걸리는데, 그 몇 초를 어긋난 것으로
 * 세면 목록이 매일 수백 건이 된다.
 */
@Mapper
public interface ConsistencyMapper {

    /** 수납은 있는데 고지가 아직 미납. */
    List<Map<String, Object>> selectPaidButUnbilled(@Param("targetYm") String targetYm,
                                              @Param("graceMin") int graceMin);

    /** 고지는 수납인데 수납 행이 없다. */
    List<Map<String, Object>> selectBilledButUnpaid(@Param("targetYm") String targetYm,
                                              @Param("graceMin") int graceMin);

    /** 고지는 수납인데 미납 행이 살아 있다. */
    List<Map<String, Object>> selectPaidButArrearAlive(@Param("targetYm") String targetYm,
                                              @Param("graceMin") int graceMin);

    /** 취소했는데 미납이 안 되살아났다. */
    List<Map<String, Object>> selectCanceledButArrearGone(@Param("targetYm") String targetYm,
                                              @Param("graceMin") int graceMin);

    /** 결제원 결과는 정상인데 수납 행이 없다. 19.1절 사고가 남기는 자국이다. */
    List<Map<String, Object>> selectDebitWithoutPayment(@Param("targetYm") String targetYm);

    /** 어긋난 건이 발신 보관함 어디에 있는지 본다. 19.5절 처리 갈래표의 근거다. */
    Map<String, Object> selectOutboxState(@Param("bizKey") String bizKey);

    int insertCheckItem(Map<String, Object> item);

    int countCheckItem(@Param("checkYmd") String checkYmd);
}
