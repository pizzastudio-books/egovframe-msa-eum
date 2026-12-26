package kr.go.waterbill.payment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 수납 서비스. 19장에서 본체에서 분리했다.
 *
 * 가진 일이 세 가지다.
 *   수납 등록과 취소를 받아 tb_payment에 쓴다
 *   같은 트랜잭션에서 발신 보관함에 사건을 남긴다
 *   보관함에 쌓인 사건을 브로커로 내보낸다
 *
 * 고지와 미납은 안 건드린다. 그쪽 주인은 본체다(15.4절). 본체가 사건을 받아 고친다.
 */
@SpringBootApplication
@EnableScheduling
public class PaymentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
    }
}
