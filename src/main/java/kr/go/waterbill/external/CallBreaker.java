package kr.go.waterbill.external;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 반복 실패하는 상대를 일시 격리한다. 17.4 절에서 넣었다.
 *
 * 시간 제한만 걸면 상대가 안 답할 때 요청마다 그 시간을 기다린다. 제한이 3 초면
 * 요청 100 건이 300 초를 나눠 쓴다. 상대가 죽은 것이 분명한데도 계속 두드린다.
 *
 * 여기서는 실패가 이어지면 한동안 아예 안 부른다. 부르지 않으면 스레드가 안 잠기고,
 * 상대에게도 회복할 틈이 생긴다.
 *
 * 상태가 셋이다.
 *   닫힘  평소. 그대로 부른다
 *   열림  실패가 이어져 안 부른다. 부르는 쪽은 바로 실패를 받는다
 *   반개  열린 지 일정 시간이 지났다. 한 건만 넣어 보고 되면 닫는다
 *
 * 상대마다 따로 센다. 문자 발송이 죽었다고 행정정보까지 막으면 안 된다.
 *
 * 이 판단은 파드 안에 있다. 파드가 2 개면 각자 센다. 파드마다 상태가 다를 수 있고,
 * 그것이 문제가 되는 시점은 20 장에서 지표를 한곳으로 모을 때다.
 */
@Component
public class CallBreaker {

    private static final Logger log = LoggerFactory.getLogger(CallBreaker.class);

    /** 몇 번 이어서 실패하면 여는가. */
    @Value("${external.breaker.fail.threshold:5}")
    private int failThreshold;

    /** 열린 뒤 얼마나 두었다가 한 건 넣어 보는가. */
    @Value("${external.breaker.open.ms:30000}")
    private long openMs;

    private final Map<String, AtomicInteger> failCount = new ConcurrentHashMap<String, AtomicInteger>();
    private final Map<String, AtomicLong> openedAt = new ConcurrentHashMap<String, AtomicLong>();

    /**
     * 지금 부를 수 있는지 묻는다.
     *
     * 열려 있으면 {@code false} 다. 부르는 쪽은 상대를 안 부르고 대체 처리로 간다.
     */
    public boolean allow(String target) {
        AtomicLong opened = openedAt.get(target);
        if (opened == null) {
            return true;
        }
        long since = System.currentTimeMillis() - opened.get();
        if (since < openMs) {
            return false;
        }
        // 반개. 한 건만 넣어 본다
        log.info("차단을 반쯤 연다 - {} 열린 지 {}초", target, Long.valueOf(since / 1000));
        return true;
    }

    /** 잘 됐다. 센 것을 지운다. */
    public void onSuccess(String target) {
        AtomicInteger count = failCount.get(target);
        if (count != null) {
            count.set(0);
        }
        if (openedAt.remove(target) != null) {
            log.info("차단을 닫는다 - {}", target);
        }
    }

    /** 실패했다. 문턱을 넘으면 연다. */
    public void onFailure(String target) {
        AtomicInteger count = failCount.get(target);
        if (count == null) {
            count = new AtomicInteger(0);
            failCount.putIfAbsent(target, count);
            count = failCount.get(target);
        }
        int now = count.incrementAndGet();
        if (now >= failThreshold && !openedAt.containsKey(target)) {
            openedAt.put(target, new AtomicLong(System.currentTimeMillis()));
            log.warn("차단을 연다 - {} 이어진 실패 {}건", target, Integer.valueOf(now));
        }
    }

    /** 지금 열려 있는가. 20.4절 지표로 내보낼 값이다. */
    public boolean isOpen(String target) {
        return openedAt.containsKey(target);
    }

    /** 열려 있어 안 불렀을 때 나는 예외. */
    public static class OpenException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        public OpenException(String target) {
            super("연계가 막혀 있어 부르지 않았습니다: " + target);
        }
    }
}
