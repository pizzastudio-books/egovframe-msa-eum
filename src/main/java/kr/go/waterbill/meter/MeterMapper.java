package kr.go.waterbill.meter;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MeterMapper {

    List<MeterVO> selectList(MeterSearchVO search);

    int selectListCount(MeterSearchVO search);

    MeterVO selectMeter(@Param("meterNo") String meterNo);

    /** 교체 뒤 새 계량기를 넣는다. 같은 번호로 다시 다는 경우가 있어 덮어쓰기로 만들었다 */
    int mergeMeter(MeterVO meter);

    /** 마지막 지침만 바꾼다 */
    int updateLastIdx(@Param("meterNo") String meterNo,
                      @Param("lastIdx") java.math.BigDecimal lastIdx);

    /** 철거 처리. remove_dt 를 넣고 use_yn 을 'N' 으로 바꾼다 */
    int updateRemove(MeterVO meter);

    int insertHist(MeterHistVO hist);

    List<MeterHistVO> selectHistList(@Param("meterNo") String meterNo);

    /** 야간 배치가 쓰는 목록. 설치한 지 8년이 넘고 아직 쓰는 계량기 */
    List<MeterVO> selectOldMeterList(@Param("baseYear") int baseYear);
}
