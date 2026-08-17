package kr.go.waterbill.event;

import javax.annotation.Resource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kr.go.waterbill.arrear.ArrearService;
import kr.go.waterbill.payment.PaymentMapper;
import kr.go.waterbill.payment.PaymentVO;

/**
 * 수납 서비스가 보낸 사건을 받아 고지와 미납을 고친다. 19.3절.
 *
 * 이 두 표의 주인이 본체다(15.4절). 수납 서비스는 자기 표만 고치고 나머지는
 * 사건으로 넘긴다. 그 나머지를 여기서 처리한다.
 *
 * 같은 사건이 두 번 올 수 있다. 전송 프로세스가 보낸 시각을 적기 전에 죽으면
 * 다음 회차가 같은 행을 다시 보낸다. 그래서 처리한 사건 식별자를 먼저 넣어 보고,
 * 이미 있으면 그 사건을 버린다. 기본 키가 중복을 막는다.
 */
@Service
public class PaymentEventHandler {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventHandler.class);

    @Resource
    private PaymentMapper paymentMapper;

    @Resource
    private ArrearService arrearService;

    @Resource
    private EventSeenMapper eventSeenMapper;

    /**
     * 사건 하나를 처리한다.
     *
     * 중복 방지 표와 업무 표를 한 트랜잭션에서 고친다. 업무 처리가 실패하면
     * 중복 방지 행도 같이 되돌아가므로 다음 회차에 다시 시도할 수 있다.
     *
     * @return 처리했으면 true, 이미 본 사건이라 버렸으면 false
     */
    @Transactional
    public boolean handle(PaymentEvent event) {
        try {
            eventSeenMapper.insertSeen(event.getEventId(), event.getEventType(),
                    event.getBillYm() + "-" + event.getCustNo());
        } catch (DuplicateKeyException e) {
            log.info("이미 처리한 사건이다. 버린다. 사건={} 종류={}",
                    event.getEventId(), event.getEventType());
            return false;
        }

        if ("PAYMENT_DONE".equals(event.getEventType())) {
            paymentMapper.updateBillPayStat(event.getBillYm(), event.getCustNo(), "20");
            arrearService.clear(event.getBillYm(), event.getCustNo());
            log.info("수납 사건 처리. 고지연월={} 수용가={} 수납번호={}",
                    new Object[] { event.getBillYm(), event.getCustNo(),
                            Long.valueOf(event.getPaySeq()) });

        } else if ("PAYMENT_CANCELED".equals(event.getEventType())) {
            // 19.4절 보상 처리. 고지를 미납으로 되돌리고 미납 행을 되살린다.
            // 되살리는 일은 취소 화면이 부르던 메서드를 그대로 쓴다. 업무에 이미
            // 있던 처리라 새로 만들 것이 없다
            paymentMapper.updateBillPayStat(event.getBillYm(), event.getCustNo(), "10");
            PaymentVO paid = paymentMapper.selectPayment(event.getPaySeq());
            if (paid != null) {
                java.math.BigDecimal arrearAmt = paid.getTotalAmt() == null
                        ? paid.getPayAmt() : paid.getTotalAmt();
                arrearService.restore(event.getBillYm(), event.getCustNo(),
                        arrearAmt, paid.getDueDt());
            }
            log.info("수납 취소 사건 처리. 고지연월={} 수용가={} 수납번호={}",
                    new Object[] { event.getBillYm(), event.getCustNo(),
                            Long.valueOf(event.getPaySeq()) });

        } else {
            log.warn("모르는 사건 종류다. 버린다. 종류={}", event.getEventType());
        }
        return true;
    }
}
