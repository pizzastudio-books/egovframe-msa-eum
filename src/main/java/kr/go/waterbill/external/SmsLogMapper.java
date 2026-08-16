package kr.go.waterbill.external;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SmsLogMapper {

    int insertSmsLog(SmsLogVO smsLog);

    List<SmsLogVO> selectByCust(@Param("custNo") String custNo,
                                @Param("limitCnt") int limitCnt);

    int selectTodayCount();
}
