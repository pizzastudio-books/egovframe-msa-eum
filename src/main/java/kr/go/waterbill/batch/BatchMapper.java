package kr.go.waterbill.batch;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 야간 배치의 순서 확인용 조회.
 *
 * 업무 처리는 각 묶음의 서비스가 한다. 여기에는 앞 단계가 끝났는지 테이블 상태로
 * 확인하는 건수 조회만 둔다. 배치를 실행할지 말지를 이 숫자로 가른다.
 */
@Mapper
public interface BatchMapper {

    /** 그 달에 아직 마감하지 않은 구역 수. 0이어야 요금 산정이 돈다. */
    int selectOpenPlanCount(@Param("planYm") String planYm);

    /** 그 달 부과 건수. 0보다 커야 고지서 발송이 돈다. */
    int selectBillCount(@Param("billYm") String billYm);

    /** 그 달 고지 중 발송을 시도조차 안 한 건수. 0이어야 미납 이월이 돈다. */
    int selectNoticeNotSentCount(@Param("billYm") String billYm);

    /** 납부 마감일이 지난 미납 고지 건수. 미납 이월 배치가 로그에 남긴다. */
    int selectOverdueCount();

    /** 가장 최근 부과 연월. 재실행 화면 위에 보여 준다. */
    String selectLatestBillYm();

    // TODO 점검 지적 사항
    // 화면에서 받은 연월을 그대로 SQL 문자열에 넣는다. batch-mapper.xml 을 같이 확인할 것.
    int selectBillCountByYm(@Param("billYm") String billYm);
}
