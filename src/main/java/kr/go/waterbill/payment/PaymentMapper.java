package kr.go.waterbill.payment;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 수납 매퍼.
 *
 * updateBillPayStat 이 tb_bill 을 고친다. 부과 쪽 테이블인데 수납 매퍼가 직접 고친다.
 * 수납과 고지 상태를 한 트랜잭션으로 처리하려고 2013년에 이렇게 만들었다.
 * 19장에서 수납을 분리하면 이 한 트랜잭션이 끊긴다.
 */
@Mapper
public interface PaymentMapper {

    List<PaymentVO> selectPaymentList(PaymentSearchVO search);

    int selectPaymentCount(PaymentSearchVO search);

    PaymentVO selectPayment(@Param("paySeq") long paySeq);

    List<PaymentVO> selectPaymentByBill(@Param("billYm") String billYm,
                                        @Param("custNo") String custNo);

    /** 수납 화면에 보일 고지 정보. tb_bill 과 tb_cust 를 조인해서 담아 온다. */
    PaymentVO selectBillForPay(@Param("billYm") String billYm,
                               @Param("custNo") String custNo);

    int insertPayment(PaymentVO payment);

    int updateCancelYn(@Param("paySeq") long paySeq);

    /** 고지 상태 코드 — 10 미납 · 20 수납 · 30 취소 */
    int updateBillPayStat(@Param("billYm") String billYm,
                          @Param("custNo") String custNo,
                          @Param("payStatCd") String payStatCd);

    int insertPaymentCancel(PaymentCancelVO cancel);

    List<PaymentCancelVO> selectCancelList(PaymentSearchVO search);

    int selectCancelCount(PaymentSearchVO search);
}
