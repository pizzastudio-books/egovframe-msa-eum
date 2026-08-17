package kr.go.waterbill.billing;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 요금 산정 서비스.
 *
 * 16장에서 본체에서 떼어 낸 첫 서비스다. 데이터베이스를 안 본다.
 * 사용량·용도·단가표·감면율을 요청으로 받아 구간 내역과 합계를 돌려준다.
 */
@SpringBootApplication
public class BillingServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BillingServiceApplication.class, args);
    }
}
