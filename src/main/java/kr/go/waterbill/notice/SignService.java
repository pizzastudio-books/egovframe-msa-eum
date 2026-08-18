package kr.go.waterbill.notice;

import java.io.UnsupportedEncodingException;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * 고지서 전자서명.
 *
 * libsign.so 를 못 읽으면 서명 없이 넘어간다. 2016년에 서버를 옮기다가 .so 를 빠뜨린 적이
 * 있는데, 그때 고지서가 서명 없이 두 달 나갔다. 그 뒤로도 이 자리를 그대로 두었다.
 * 4장에서 이 문제를 다시 본다.
 */
@Service
public class SignService {

    private static final Logger log = LoggerFactory.getLogger(SignService.class);

    /**
     * 서명을 어디서 받을지 정하는 스위치. 18.2 절에서 넣었다.
     *
     * jni      본체 안에서 직접 부른다. 이미지에 libsign.so 가 있어야 한다
     * remote   서명 서비스를 부른다
     *
     * 15.3 절의 롤백 스위치와 같은 자리다. 서명 서비스에 문제가 생기면
     * 이 값을 jni 로 되돌리고 옛 판 본체 이미지로 배포한다.
     */
    @Value("${sign.mode:remote}")
    private String mode;

    @Resource
    private SignClient signClient;

    private SignNative signNative;

    @PostConstruct
    public void init() {
        if (!"jni".equals(mode)) {
            log.info("서명은 서명 서비스가 합니다.");
            return;
        }
        try {
            signNative = new SignNative();
            log.info("전자서명 모듈을 읽었습니다.");
        } catch (UnsatisfiedLinkError e) {
            // 지저분한 부분 — 예외를 삼키고 로그만 남긴다. 서명 없이 고지서가 나간다.
            log.error("전자서명 모듈(libsign.so)을 읽지 못했습니다. 서명 없이 넘어갑니다.", e);
            signNative = null;
        } catch (Throwable t) {
            log.error("전자서명 모듈을 준비하지 못했습니다.", t);
            signNative = null;
        }
    }

    /**
     * 고지서 한 건에 서명한다. 모듈이 없으면 null 을 돌려준다.
     * 부르는 쪽에서 null 을 확인하지 않아도 발송은 그대로 진행된다.
     */
    public String sign(String billYm, String custNo, String pdfPath) {
        if (!"jni".equals(mode)) {
            return signClient.sign(toBytes(billYm + "|" + custNo + "|" + pdfPath));
        }
        if (signNative == null) {
            log.warn("전자서명 모듈이 없어 서명을 건너뜁니다. {} {}", billYm, custNo);
            return null;
        }
        try {
            byte[] data = toBytes(billYm + "|" + custNo + "|" + pdfPath);
            byte[] value = signNative.sign(data);
            return toHex(value);
        } catch (UnsatisfiedLinkError e) {
            log.error("서명을 만들지 못했습니다. {} {}", billYm, custNo, e);
            return null;
        } catch (Exception e) {
            log.error("서명을 만들지 못했습니다. {} {}", billYm, custNo, e);
            return null;
        }
    }

    /** 서명 값이 맞는지 확인한다. 모듈이 없으면 확인하지 않고 true 를 돌려준다. */
    public boolean verify(String billYm, String custNo, String pdfPath, String signValue) {
        if (!"jni".equals(mode)) {
            if (signValue == null) {
                return true;
            }
            return signClient.verify(toBytes(billYm + "|" + custNo + "|" + pdfPath), signValue);
        }
        if (signNative == null || signValue == null) {
            return true;
        }
        try {
            byte[] data = toBytes(billYm + "|" + custNo + "|" + pdfPath);
            return signNative.verify(data, fromHex(signValue));
        } catch (UnsatisfiedLinkError e) {
            log.error("서명을 확인하지 못했습니다. {} {}", billYm, custNo, e);
            return true;
        } catch (Exception e) {
            log.error("서명을 확인하지 못했습니다. {} {}", billYm, custNo, e);
            return true;
        }
    }

    private byte[] toBytes(String text) {
        try {
            return text.getBytes("UTF-8");
        } catch (UnsupportedEncodingException e) {
            return text.getBytes();
        }
    }

    /** 서명 값을 16진수 문자열로 바꾼다. tb_bill_notice.sign_value 에 이 형태로 담는다. */
    private String toHex(byte[] value) {
        if (value == null) {
            return null;
        }
        StringBuilder buffer = new StringBuilder();
        for (int i = 0; i < value.length; i++) {
            String one = Integer.toHexString(value[i] & 0xFF);
            if (one.length() == 1) {
                buffer.append("0");
            }
            buffer.append(one);
        }
        return buffer.toString();
    }

    private byte[] fromHex(String text) {
        int length = text.length() / 2;
        byte[] value = new byte[length];
        for (int i = 0; i < length; i++) {
            value[i] = (byte) Integer.parseInt(text.substring(i * 2, i * 2 + 2), 16);
        }
        return value;
    }
}
