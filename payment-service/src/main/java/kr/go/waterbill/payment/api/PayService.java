package kr.go.waterbill.payment.api;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kr.go.waterbill.payment.outbox.OutboxStore;
import kr.go.waterbill.payment.store.PaymentStore;

/**
 * 수납 등록과 취소. 19장의 무대다.
 *
 * 본체에 있던 register는 표 3개를 한 트랜잭션에서 고쳤다. 여기서는 자기 표 하나만
 * 고치고, 나머지 2개에 해야 할 일을 사건으로 남긴다. 사건은 같은 트랜잭션에서
 * 발신 보관함에 들어간다.
 */
@Service
public class PayService {

    private static final Logger log = LoggerFactory.getLogger(PayService.class);

    private final PaymentStore payments;
    private final OutboxStore outbox;

    public PayService(PaymentStore payments, OutboxStore outbox) {
        this.payments = payments;
        this.outbox = outbox;
    }

    /** 등록 결과. 수납 번호와 사건 식별자를 같이 준다. */
    public record PayResult(long paySeq, String eventId) { }

    @Transactional
    public PayResult register(String billYm, String custNo, String payWayCd, String regId) {
        Map<String, Object> bill = payments.selectBill(billYm, custNo);
        if (bill == null) {
            throw new IllegalStateException("고지 내역이 없습니다.");
        }
        if (payments.paidAlready(billYm, custNo)) {
            throw new IllegalStateException("이미 수납 처리된 고지입니다.");
        }

        long payAmt = ((Number) bill.get("total_amt")).longValue();
        long paySeq = payments.insertPayment(billYm, custNo, payAmt, payWayCd, regId);

        // 고지와 미납을 여기서 안 고친다. 그 표의 주인은 본체다.
        // 대신 사건을 남긴다. 수납 행과 같이 커밋된다.
        String bizKey = billYm + "-" + custNo;
        String eventId = outbox.newEventId();
        String payload = "{\"eventId\":\"" + eventId
                + "\",\"eventType\":\"PAYMENT_DONE\",\"billYm\":\"" + billYm
                + "\",\"custNo\":\"" + custNo + "\",\"paySeq\":" + paySeq
                + ",\"payAmt\":" + payAmt + ",\"payWayCd\":\"" + payWayCd
                + "\",\"regId\":\"" + regId + "\"}";
        outbox.append(eventId, "PAYMENT_DONE", bizKey, payload);

        log.info("수납 등록. 고지연월={} 수용가={} 금액={} 수납번호={} 사건={}",
                new Object[] { billYm, custNo, Long.valueOf(payAmt),
                        Long.valueOf(paySeq), eventId });
        return new PayResult(paySeq, eventId);
    }

    @Transactional
    public String cancel(long paySeq, String cancelRsnCd, String regId) {
        Map<String, Object> payment = payments.selectPayment(paySeq);
        if (payment == null) {
            throw new IllegalStateException("수납 내역이 없습니다.");
        }
        if ("Y".equals(payment.get("cancel_yn"))) {
            throw new IllegalStateException("이미 취소된 수납입니다.");
        }
        payments.cancelPayment(paySeq, cancelRsnCd, regId);

        String billYm = (String) payment.get("bill_ym");
        String custNo = (String) payment.get("cust_no");
        String bizKey = billYm + "-" + custNo;
        String eventId = outbox.newEventId();
        String payload = "{\"eventId\":\"" + eventId
                + "\",\"eventType\":\"PAYMENT_CANCELED\",\"billYm\":\"" + billYm
                + "\",\"custNo\":\"" + custNo + "\",\"paySeq\":" + paySeq
                + ",\"cancelRsnCd\":\"" + cancelRsnCd + "\",\"regId\":\"" + regId + "\"}";
        outbox.append(eventId, "PAYMENT_CANCELED", bizKey, payload);

        log.info("수납 취소. 수납번호={} 사유={} 사건={}",
                new Object[] { Long.valueOf(paySeq), cancelRsnCd, eventId });
        return eventId;
    }
}
