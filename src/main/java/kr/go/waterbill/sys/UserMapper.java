package kr.go.waterbill.sys;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {

    UserVO selectByIdAndPasswd(@Param("userId") String userId, @Param("passwd") String passwd);

    int updateLastLogin(@Param("userId") String userId);
}
