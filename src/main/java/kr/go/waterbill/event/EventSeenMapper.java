package kr.go.waterbill.event;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 받아서 처리한 사건. 19.3절. */
@Mapper
public interface EventSeenMapper {

    /**
     * 사건 식별자를 남긴다. 이미 있으면 기본 키에 걸려 예외가 난다.
     * 부르는 쪽이 그 예외로 중복을 가려낸다.
     */
    int insertSeen(@Param("eventId") String eventId,
                   @Param("eventType") String eventType,
                   @Param("bizKey") String bizKey);

    int countSeen(@Param("eventId") String eventId);
}
