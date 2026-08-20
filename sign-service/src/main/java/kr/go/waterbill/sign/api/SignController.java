package kr.go.waterbill.sign.api;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kr.go.waterbill.notice.SignNative;

/**
 * 서명 창구.
 *
 * 원문을 16진수 문자열로 받아 서명값을 16진수 문자열로 돌려준다.
 * 본체가 쓰던 값과 같은 형태다(tb_bill_notice.sign_value).
 */
@RestController
@RequestMapping("/api/sign")
public class SignController {

    private static final Logger log = LoggerFactory.getLogger(SignController.class);

    private final SignNative signNative = new SignNative();

    @PostMapping
    public ResponseEntity<Map<String, String>> sign(@RequestBody Map<String, String> req) {
        String hex = req.get("data");
        if (hex == null || hex.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "원문이 없습니다."));
        }
        byte[] value = signNative.sign(fromHex(hex));
        return ResponseEntity.ok(Map.of("signValue", toHex(value)));
    }

    @PostMapping("/verify")
    public ResponseEntity<Map<String, Boolean>> verify(@RequestBody Map<String, String> req) {
        boolean ok = signNative.verify(fromHex(req.get("data")), fromHex(req.get("signValue")));
        return ResponseEntity.ok(Map.of("valid", Boolean.valueOf(ok)));
    }

    /** 모듈이 실제로 읽혔는지 확인한다. 준비 상태 프로브가 이 창구를 쓴다. */
    @PostMapping("/ping")
    public ResponseEntity<Map<String, String>> ping() {
        byte[] value = signNative.sign("ping".getBytes());
        return ResponseEntity.ok(Map.of("signValue", toHex(value)));
    }

    private static byte[] fromHex(String hex) {
        int len = hex.length() / 2;
        byte[] out = new byte[len];
        for (int i = 0; i < len; i++) {
            out[i] = (byte) Integer.parseInt(hex.substring(i * 2, i * 2 + 2), 16);
        }
        return out;
    }

    private static String toHex(byte[] value) {
        StringBuilder sb = new StringBuilder(value.length * 2);
        for (int i = 0; i < value.length; i++) {
            sb.append(String.format("%02x", Byte.valueOf(value[i])));
        }
        return sb.toString();
    }
}
