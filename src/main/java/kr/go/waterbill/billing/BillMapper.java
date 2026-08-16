package kr.go.waterbill.billing;

import java.math.BigDecimal;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import kr.go.waterbill.common.Paging;

/**
 * 요금 산정과 조회.
 *
 * 검침 실적과 수용가, 감면, 공통코드를 함께 읽는다. 요금 산정만 별도로 보면 조회가
 * 네 테이블에 걸쳐 있다. 13장과 16장에서 이 조회가 경계에 걸린다.
 */
@Mapper
public interface BillMapper {

    /** 검침 마감 여부. 마감이 안 된 구역은 부과하지 않는다. */
    String selectReadingCloseYn(@Param("planYm") String planYm, @Param("areaCd") String areaCd);

    List<String> selectClosedAreaList(@Param("planYm") String planYm);

    TariffVO selectTariff(@Param("tariffYm") String tariffYm, @Param("useTypeCd") String useTypeCd);

    List<TariffStepVO> selectTariffStepList(@Param("tariffYm") String tariffYm,
                                            @Param("useTypeCd") String useTypeCd);

    List<BillTargetVO> selectTargetList(@Param("readYm") String readYm,
                                        @Param("areaCd") String areaCd);

    BillTargetVO selectTarget(@Param("readYm") String readYm, @Param("custNo") String custNo);

    int insertBill(BillVO bill);

    int deleteBillDetail(@Param("billYm") String billYm, @Param("custNo") String custNo);

    int insertBillDetail(BillDetailVO detail);

    int deleteBillStep(@Param("billYm") String billYm, @Param("custNo") String custNo);

    int insertBillStep(BillStepVO step);

    List<BillVO> selectBillList(@Param("search") BillSearchVO search,
                                @Param("paging") Paging paging);

    int selectBillCount(@Param("search") BillSearchVO search);

    BillVO selectBill(@Param("billYm") String billYm, @Param("custNo") String custNo);

    List<BillDetailVO> selectBillDetailList(@Param("billYm") String billYm,
                                            @Param("custNo") String custNo);

    List<BillStepVO> selectBillStepList(@Param("billYm") String billYm,
                                        @Param("custNo") String custNo);

    List<BillAdjustVO> selectAdjustList(@Param("billYm") String billYm,
                                        @Param("custNo") String custNo);

    int insertAdjust(BillAdjustVO adjust);

    BigDecimal selectAdjustSum(@Param("billYm") String billYm, @Param("custNo") String custNo);

    int updateBillTotal(BillVO bill);

    /** 익명 요금 조회. 고지서 번호와 이름 뒤 두 글자가 맞아야 한 건이 나온다. */
    BillVO selectBillForInquiry(@Param("billYm") String billYm,
                                @Param("custNo") String custNo,
                                @Param("custNmTail") String custNmTail);
}
