package kr.go.waterbill.arrear;

import java.util.List;

import javax.annotation.Resource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 독촉 야간 배치.
 *
 * 웹과 같은 프로세스에서 돈다. 독촉 문자는 한 번 나가면 되돌릴 수 없어서 배치가 두 번
 * 실행되면 같은 수용가에게 문자가 두 번 간다. 11장에서 다룬다.
 *
 * 미납 이월과 가산금 계산은 kr.go.waterbill.batch.ArrearNoticeBatch 가 매월 1일에 돌린다.
 * 여기서는 독촉만 처리한다.
 */
@Component
public class ArrearNoticeBatch {

    private static final Logger log = LoggerFactory.getLogger(ArrearNoticeBatch.class);

    @Resource
    private ArrearService arrearService;

    /**
     * 매월 5일 새벽 1시 30분. 독촉 대상을 뽑고 문자를 보낸다.
     *
     * 1차는 3개월, 2차는 6개월, 단수 예고는 12개월 이상 밀린 수용가다.
     * 문자 발송은 한 사람씩 순서대로 부른다. 대상이 많은 달에는 새벽 내내 돈다.
     */
    @Scheduled(cron = "0 30 1 5 * *")
    public void makeAndSendNotice() {
        arrearService.makeNotice("10", 3, "BATCH");
        arrearService.makeNotice("20", 6, "BATCH");
        arrearService.makeNotice("30", 12, "BATCH");

        ArrearSearchVO search = new ArrearSearchVO();
        search.setSendYn("N");
        search.setSize(5000);
        List<ArrearNoticeVO> list = arrearService.getNoticeList(search);
        for (int i = 0; i < list.size(); i++) {
            ArrearNoticeVO notice = list.get(i);
            arrearService.sendNotice(notice.getNoticeSeq().longValue());
        }
        log.info("독촉 배치 종료. 발송 대상={}건", Integer.valueOf(list.size()));
    }
}
