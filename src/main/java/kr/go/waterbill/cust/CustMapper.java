package kr.go.waterbill.cust;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CustMapper {

    List<CustVO> selectList(CustSearchVO search);

    int selectListCount(CustSearchVO search);

    CustVO selectCust(@Param("custNo") String custNo);

    /** 수용가 번호를 새로 딴다. 급수구역 코드 뒤에 일련번호 여섯 자리를 이어 만든다 */
    String selectNextCustNo(@Param("areaCd") String areaCd);

    int insertCust(CustVO cust);

    int updateCust(CustVO cust);

    /** 폐전 처리. 지우지 않고 use_yn 과 close_dt 만 바꾼다 */
    int updateClose(CustVO cust);

    /** 검색 화면의 급수구역 목록. 기준정보인데 common 에 없어서 여기에 두었다 */
    List<Map<String, Object>> selectAreaList();

    /** 용도 목록. 이것도 기준정보다 */
    List<Map<String, Object>> selectUseTypeList();

    /**
     * 수용가 상세에 보여 줄 최근 검침 이력이다.
     * 검침 화면 쪽 매퍼를 부르지 않고 tb_reading 을 여기서 바로 조인한다.
     * 13장에서 경계를 그을 때 이 조인이 걸린다.
     */
    List<Map<String, Object>> selectRecentReading(@Param("custNo") String custNo);
}
