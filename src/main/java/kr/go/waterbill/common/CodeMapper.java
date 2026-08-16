package kr.go.waterbill.common;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CodeMapper {

    List<CodeVO> selectByGroup(@Param("grpCd") String grpCd);

    String selectCodeName(@Param("grpCd") String grpCd, @Param("cd") String cd);
}
