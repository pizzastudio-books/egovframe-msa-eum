package kr.go.waterbill.external;

import java.net.HttpURLConnection;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 밖으로 나가는 호출에 시간 제한을 건다. 17.3 절에서 넣었다.
 *
 * 그 전에는 여덟 곳 어디에도 제한이 없었다. 상대가 안 답하면 그 스레드는 끝까지
 * 기다렸고, 등록 요청 260 건이면 10 초에 톰캣 스레드 200 개가 다 잠겼다(17.1절).
 *
 * 값은 코드가 아니라 설정에 둔다. 상대 기관의 사정이 바뀌면 이미지를 다시 만들지
 * 않고 컨피그맵만 고친다(9.2절).
 *
 * 경로마다 값이 다르다. 사람이 기다리는 화면과 야간에 도는 배치는 버틸 수 있는
 * 시간이 다르기 때문이다.
 */
@Component
public class CallLimit {

    /** 화면에서 부르는 호출. 사람이 기다린다. */
    @Value("${external.timeout.screen.connect.ms:2000}")
    private int screenConnectMs;

    @Value("${external.timeout.screen.read.ms:3000}")
    private int screenReadMs;

    /** 배치에서 부르는 호출. 사람이 안 기다린다. 대신 건당 상한을 둔다. */
    @Value("${external.timeout.batch.connect.ms:3000}")
    private int batchConnectMs;

    @Value("${external.timeout.batch.read.ms:10000}")
    private int batchReadMs;

    /** 화면 경로에 건다. */
    public void applyScreen(HttpURLConnection conn) {
        conn.setConnectTimeout(screenConnectMs);
        conn.setReadTimeout(screenReadMs);
    }

    /** 배치 경로에 건다. */
    public void applyBatch(HttpURLConnection conn) {
        conn.setConnectTimeout(batchConnectMs);
        conn.setReadTimeout(batchReadMs);
    }

    public int getScreenReadMs() {
        return screenReadMs;
    }

    public int getBatchReadMs() {
        return batchReadMs;
    }
}
