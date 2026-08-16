package kr.go.waterbill.reading;

import java.math.BigDecimal;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 검침 실적·이상 검침·검침 사진 조회와 등록.
 *
 * SQL 은 reading-mapper.xml 에 있다. 오라클에서 옮기면서 바뀐 문장은 그 파일에 주석으로 남겼다.
 */
@Mapper
public interface ReadingMapper {

    List<ReadingVO> selectReadingList(ReadingSearchVO search);

    int selectReadingCount(ReadingSearchVO search);

    ReadingVO selectReading(@Param("readYm") String readYm, @Param("custNo") String custNo);

    /** 검침 실적이 이미 있는가. 넣을 것인지 고칠 것인지 여기서 갈린다. */
    int selectReadingExists(@Param("readYm") String readYm, @Param("custNo") String custNo);

    /** 지난달 검침의 이번 지침. 첫 검침이면 계량기의 last_idx 를 낸다. */
    BigDecimal selectPrevIndex(@Param("custNo") String custNo, @Param("readYm") String readYm);

    /** 지난 6개월 평균 사용량. 검침이 없던 달은 셈에서 빠진다. */
    BigDecimal selectAvgTon(@Param("custNo") String custNo,
                            @Param("readYm") String readYm,
                            @Param("months") int months);

    /** 그 달에 계량기를 교체했으면 그 이력을 낸다. 없으면 null 이다. */
    MeterChangeVO selectMeterChange(@Param("meterNo") String meterNo,
                                    @Param("readYm") String readYm);

    String selectMeterNo(@Param("custNo") String custNo);

    String selectAreaCd(@Param("custNo") String custNo);

    int insertReading(ReadingVO reading);

    int updateReading(ReadingVO reading);

    /** 계량기의 마지막 지침을 이번 지침으로 고친다. */
    int updateMeterLastIdx(@Param("meterNo") String meterNo,
                           @Param("lastIdx") BigDecimal lastIdx);

    int selectDoneCount(@Param("readYm") String readYm, @Param("areaCd") String areaCd);

    int selectTargetCount(@Param("areaCd") String areaCd);

    // ── 이상 검침 ──

    int deleteError(@Param("readYm") String readYm, @Param("custNo") String custNo);

    int insertError(ReadingErrorVO error);

    List<ReadingErrorVO> selectErrorList(ReadingSearchVO search);

    int selectErrorCount(ReadingSearchVO search);

    int updateErrorConfirm(@Param("readYm") String readYm,
                           @Param("custNo") String custNo,
                           @Param("errorCd") String errorCd,
                           @Param("confirmId") String confirmId);

    // ── 검침 사진 ──

    int insertPhoto(ReadingPhotoVO photo);

    List<ReadingPhotoVO> selectPhotoList(@Param("readYm") String readYm,
                                         @Param("custNo") String custNo);

    ReadingPhotoVO selectPhoto(@Param("photoSeq") long photoSeq);
}
