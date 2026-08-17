package kr.go.waterbill.sign;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 전자서명 서비스.
 *
 * 18장에서 본체에서 분리한 두 번째 서비스다. libsign.so 를 부르는 유일한 곳이다.
 */
// 두 패키지를 함께 훑는다. SignNative 는 kr.go.waterbill.notice 에 있어야 한다.
@SpringBootApplication(scanBasePackages = {"kr.go.waterbill.sign", "kr.go.waterbill.notice"})
public class SignServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(SignServiceApplication.class, args);
    }
}
