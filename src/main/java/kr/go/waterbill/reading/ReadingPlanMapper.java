package kr.go.waterbill.reading;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 검침 계획과 마감. SQL 은 reading-plan-mapper.xml 에 있다.
 */
@Mapper
public interface ReadingPlanMapper {

    List<ReadingPlanVO> selectPlanList(@Param("planYm") String planYm,
                                       @Param("areaCd") String areaCd);

    ReadingPlanVO selectPlan(@Param("planYm") String planYm, @Param("areaCd") String areaCd);

    /**
     * 화면을 열었을 때 처음 보여 줄 연월.
     * 이번 달 계획이 아직 없으면 계획이 있는 가장 최근 연월을 낸다.
     */
    String selectDefaultPlanYm(@Param("thisYm") String thisYm);

    /** 같은 연월·구역이 이미 있으면 예정일과 검침원만 고친다. */
    int mergePlan(ReadingPlanVO plan);

    /** 대상 수와 실적 수를 다시 세어 넣는다. 검침이 한 건 들어올 때마다 돈다. */
    int updatePlanCount(@Param("planYm") String planYm, @Param("areaCd") String areaCd);

    int updatePlanClose(@Param("planYm") String planYm,
                        @Param("areaCd") String areaCd);

    /**
     * 배치가 다음 달 계획을 만들 때 쓴다. 쓰는 구역만 낸다.
     * 구역의 검침일(read_day)로 예정일을, 그 구역 수용가 수로 대상 수를 함께 낸다.
     */
    List<ReadingPlanVO> selectAreaList(@Param("planYm") String planYm);
}
