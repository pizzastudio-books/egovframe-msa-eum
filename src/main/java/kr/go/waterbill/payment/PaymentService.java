package kr.go.waterbill.payment;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kr.go.waterbill.arrear.ArrearService;

/**
 * 수납과 수납 취소.
 *
 * 수납 한 건을 넣으면서 고지 상태와 미납 상태를 함께 고친다. 세 테이블이 한 트랜잭션이다.
 * 창구 직원이 저장을 누른 순간 3개가 같이 바뀌거나 3개 다 안 바뀐다.
 * 19장에서 수납을 별도 서비스로 분리하면 이 트랜잭션이 끊긴다.
 */
@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    /** 창구에서 저장을 두 번 눌러 수납이 중복으로 들어온 것을 막는 시간. 밀리초다. */
    private static final long DUP_GUARD_MS = 3000L;

    @Resource
    private PaymentMapper paymentMapper;

    @Resource
    private ArrearService arrearService;

    /**
     * 방금 처리한 고지를 담아 두는 맵.
     *
     * 2015년에 창구에서 저장을 두 번 눌러 같은 고지가 2건 수납된 일이 있었다.
     * 그때 급하게 넣었다. 프로세스 안에 있으므로 웹 서버가 2대가 되면 막지 못한다.
     * 10장에서 이 방식이 깨지는 것을 확인한다.
     */
    private final Map<String, Long> recentPayMap = new HashMap<String, Long>();

    /* ── 조회 ────────────────────────────────────────────────── */

    public List<PaymentVO> getPaymentList(PaymentSearchVO search) {
        search.setTotalCount(paymentMapper.selectPaymentCount(search));
        return paymentMapper.selectPaymentList(search);
    }

    public PaymentVO getPayment(long paySeq) {
        return paymentMapper.selectPayment(paySeq);
    }

    public PaymentVO getBillForPay(String billYm, String custNo) {
        return paymentMapper.selectBillForPay(billYm, custNo);
    }

    public List<PaymentVO> getPaymentByBill(String billYm, String custNo) {
        return paymentMapper.selectPaymentByBill(billYm, custNo);
    }

    public List<PaymentCancelVO> getCancelList(PaymentSearchVO search) {
        search.setTotalCount(paymentMapper.selectCancelCount(search));
        return paymentMapper.selectCancelList(search);
    }

    /* ── 수납 ────────────────────────────────────────────────── */

    /**
     * 수납 등록.
     *
     * 창구·가상계좌·카드·자동이체가 모두 이 메서드로 들어온다. 수납 행을 넣고,
     * 고지를 수납으로 바꾸고, 미납이 있으면 정리로 바꾼다. 3개가 한 트랜잭션이다.
     */
    @Transactional
    public long register(PaymentVO payment, String regId) {
        PaymentVO bill = paymentMapper.selectBillForPay(payment.getBillYm(), payment.getCustNo());
        if (bill == null) {
            throw new IllegalStateException("고지 내역이 없습니다.");
        }
        if ("20".equals(bill.getPayStatCd())) {
            throw new IllegalStateException("이미 수납 처리된 고지입니다.");
        }

        String key = payment.getBillYm() + "-" + payment.getCustNo();
        synchronized (recentPayMap) {
            Long last = recentPayMap.get(key);
            long now = System.currentTimeMillis();
            if (last != null && now - last.longValue() < DUP_GUARD_MS) {
                throw new IllegalStateException("방금 처리한 고지입니다. 잠시 뒤에 다시 조회 바랍니다.");
            }
            recentPayMap.put(key, Long.valueOf(now));
        }

        if (payment.getPayDt() == null) {
            payment.setPayDt(new Date());
        }
        if (payment.getPayAmt() == null) {
            payment.setPayAmt(bill.getTotalAmt());
        }
        payment.setCancelYn("N");
        paymentMapper.insertPayment(payment);

        // 여기부터 두 번째 테이블이다. 고지를 수납으로 바꾼다.
        paymentMapper.updateBillPayStat(payment.getBillYm(), payment.getCustNo(), "20");

        // 세 번째다. 미납으로 넘어가 있던 건이면 완납으로 바꾼다.
        arrearService.clear(payment.getBillYm(), payment.getCustNo());

        log.info("수납 등록. 고지연월={} 수용가={} 금액={} 방법={} 처리자={}",
                new Object[] { payment.getBillYm(), payment.getCustNo(),
                        payment.getPayAmt(), payment.getPayWayCd(), regId });
        return payment.getPaySeq().longValue();
    }

    /* ── 수납 취소 ───────────────────────────────────────────── */

    /**
     * 수납 취소.
     *
     * 착오 수납과 중복 수납이 한 달에 몇 건씩 있다. 취소하면 수납 행에 취소 표시를 하고,
     * 고지를 미납으로 되돌리고, 미납 행을 되살린다. 가산금은 취소하는 시점에 다시 계산한다.
     * 19장 보상 처리의 무대가 이 메서드다.
     */
    @Transactional
    public void cancel(PaymentCancelVO cancel, String regId) {
        PaymentVO payment = paymentMapper.selectPayment(cancel.getPaySeq().longValue());
        if (payment == null) {
            throw new IllegalStateException("수납 내역이 없습니다.");
        }
        if ("Y".equals(payment.getCancelYn())) {
            throw new IllegalStateException("이미 취소된 수납입니다.");
        }

        if (cancel.getCancelDt() == null) {
            cancel.setCancelDt(new Date());
        }
        if (cancel.getCancelAmt() == null) {
            cancel.setCancelAmt(payment.getPayAmt());
        }
        cancel.setRegId(regId);
        paymentMapper.insertPaymentCancel(cancel);
        paymentMapper.updateCancelYn(payment.getPaySeq().longValue());

        // 고지를 미납으로 되돌린다.
        paymentMapper.updateBillPayStat(payment.getBillYm(), payment.getCustNo(), "10");

        // 미납을 되살린다. 마감일이 지난 건이면 가산금이 다시 계산된다.
        BigDecimal arrearAmt = payment.getTotalAmt() == null
                ? payment.getPayAmt() : payment.getTotalAmt();
        arrearService.restore(payment.getBillYm(), payment.getCustNo(),
                arrearAmt, payment.getDueDt());

        // 중복 방지 맵에서 지운다. 취소한 고지는 바로 다시 수납할 수 있어야 한다.
        synchronized (recentPayMap) {
            recentPayMap.remove(payment.getBillYm() + "-" + payment.getCustNo());
        }

        log.info("수납 취소. 수납번호={} 사유={} 처리자={}",
                new Object[] { payment.getPaySeq(), cancel.getReasonCd(), regId });
    }
}
