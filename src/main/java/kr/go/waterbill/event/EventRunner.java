package kr.go.waterbill.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.support.ClassPathXmlApplicationContext;

/**
 * 사건을 받는 파드의 진입점. 19.3절.
 *
 * 11.3절 배치 실행기와 같은 구조다. 톰캣을 안 거치고 스프링 컨텍스트만 만든다.
 * 다른 점은 끝나지 않고 계속 돈다는 것이다.
 */
public final class EventRunner {

    private static final Logger log = LoggerFactory.getLogger(EventRunner.class);

    private EventRunner() {
    }

    public static void main(String[] args) {
        ClassPathXmlApplicationContext context =
                new ClassPathXmlApplicationContext("classpath:config/root-context.xml");

        String servers = System.getProperty("broker.servers",
                "waterbill-broker-0.waterbill-broker:9092");
        String topic = System.getProperty("broker.topic", "waterbill.payment");
        String groupId = System.getProperty("broker.group", "waterbill-main");

        final EventConsumer consumer = new EventConsumer(
                context.getBean(PaymentEventHandler.class), servers, topic, groupId);

        // 파드를 지우면 쿠버네티스가 TERM 을 보낸다. 받던 사건을 마저 처리하고 끝낸다
        Runtime.getRuntime().addShutdownHook(new Thread() {
            public void run() {
                log.info("중단하라는 신호를 받았다.");
                consumer.stop();
            }
        });

        try {
            consumer.run();
        } finally {
            context.close();
        }
    }
}
