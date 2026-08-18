package kr.go.waterbill.reading;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * 검침 야간 배치.
 *
 * 웹과 같은 프로세스에서 돈다. 톰캣이 실행되면 배치도 함께 실행된다. 배치가 무거운 새벽에는
 * 화면 응답도 같이 느려진다. 웹 서버를 2대로 늘리면 배치가 2번 돈다.
 * 11장에서 배치를 크론잡으로 분리한다.
 */
@Service
public class ReadingBatchService {

    private static final Logger log = LoggerFactory.getLogger(ReadingBatchService.class);

    @Resource
    private ReadingPlanMapper readingPlanMapper;

    @Resource
    private ReadingPdaService readingPdaService;

    /**
     * 다음 달 검침 계획 만들기. 매월 25일 새벽 1시 30분에 돈다.
     *
     * 구역마다 계획이 하나 생긴다. 이미 있으면 예정일과 검침원만 고친다.
     */
    @Scheduled(cron = "0 30 1 25 * *")
    public void makeNextPlan() {

        String planYm = nextYm();
        List<ReadingPlanVO> areaList = readingPlanMapper.selectAreaList(planYm);
        int made = 0;

        for (int i = 0; i < areaList.size(); i++) {
            ReadingPlanVO plan = areaList.get(i);
            try {
                readingPlanMapper.mergePlan(plan);
                made++;
            } catch (Exception e) {
                // 한 구역이 틀려도 나머지는 만든다
                log.error("검침 계획 생성 실패: 연월=" + planYm + " 구역=" + plan.getAreaCd(), e);
            }
        }
        log.info("검침 계획 생성: 연월={} 구역={}개", new Object[]{planYm, made});
    }

    /**
     * 검침 단말에서 하루치 받아 반영하기. 매일 새벽 3시에 돈다.
     *
     * 위탁 업체 서버를 부른다. 상대가 응답을 늦게 주면 이 배치가 새벽 내내 끝나지 않는다.
     */
    @Scheduled(cron = "0 0 3 * * *")
    public void fetchPdaReading() {

        Date yesterday = addDay(new Date(), -1);
        String readDate = new SimpleDateFormat("yyyyMMdd").format(yesterday);
        String readYm = readDate.substring(0, 6);

        int saved = readingPdaService.fetchAndSave(readYm, readDate, "BATCH");
        log.info("단말 검침 배치 종료: 검침일={} 반영={}건", new Object[]{readDate, saved});
    }

    private String nextYm() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MONTH, 1);
        return new SimpleDateFormat("yyyyMM").format(calendar.getTime());
    }

    private Date addDay(Date base, int day) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(base);
        calendar.add(Calendar.DAY_OF_MONTH, day);
        return calendar.getTime();
    }
}
