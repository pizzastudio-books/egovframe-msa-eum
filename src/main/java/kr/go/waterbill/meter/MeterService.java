package kr.go.waterbill.meter;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kr.go.waterbill.common.CodeService;

/**
 * 계량기 조회와 교체.
 *
 * 교체는 이력을 남기고 tb_meter의 마지막 지침을 바꾸는 처리다. 검침은 이 마지막 지침을
 * 다음 달 이전 지침으로 쓴다. 그래서 여기서 값을 잘못 넣으면 다음 달 요금이 틀어진다.
 */
@Service
public class MeterService {

    private static final Logger log = LoggerFactory.getLogger(MeterService.class);

    @Resource
    private MeterMapper meterMapper;

    @Resource
    private CodeService codeService;

    /**
     * 오늘 교체한 건수를 프로세스 안에서 센다. 화면 위쪽에 그 값을 보여 준다.
     * 서버가 한 대일 때 만든 방식이다. 10장에서 파드가 2개가 되면 두 파드의 값이 달라진다.
     */
    private static final Map<String, Integer> CHANGE_COUNT = new HashMap<String, Integer>();

    public List<MeterVO> getMeterList(MeterSearchVO search) {
        int total = meterMapper.selectListCount(search);
        search.setTotalCount(total);
        if (total == 0) {
            return new ArrayList<MeterVO>();
        }
        return meterMapper.selectList(search);
    }

    public MeterVO getMeter(String meterNo) {
        return meterMapper.selectMeter(meterNo);
    }

    public List<MeterHistVO> getHistList(String meterNo) {
        List<MeterHistVO> list = meterMapper.selectHistList(meterNo);
        for (int i = 0; i < list.size(); i++) {
            MeterHistVO hist = list.get(i);
            hist.setReasonNm(codeService.getCodeName("MTRSN", hist.getReasonCd()));
        }
        return list;
    }

    public int getTodayChangeCount() {
        Integer count = CHANGE_COUNT.get(todayKey());
        return count == null ? 0 : count.intValue();
    }

    /**
     * 계량기 교체.
     *
     * 번호가 그대로면 마지막 지침만 바꾸고, 번호가 바뀌면 예전 계량기를 철거 처리한 뒤
     * 새 번호로 한 행을 만든다. 어느 쪽이나 이력을 한 개 남긴다.
     */
    @Transactional
    public void changeMeter(MeterHistVO hist) {
        MeterVO old = meterMapper.selectMeter(hist.getOldMeterNo());
        if (old == null) {
            throw new IllegalArgumentException("계량기를 찾을 수 없습니다. " + hist.getOldMeterNo());
        }
        if (hist.getChangeDt() == null) {
            hist.setChangeDt(new Date());
        }
        hist.setOldIdx(old.getLastIdx());

        meterMapper.insertHist(hist);

        if (hist.getOldMeterNo().equals(hist.getMeterNo())) {
            meterMapper.updateLastIdx(hist.getMeterNo(), hist.getNewIdx());
        } else {
            old.setRemoveDt(hist.getChangeDt());
            meterMapper.updateRemove(old);

            MeterVO neo = new MeterVO();
            neo.setMeterNo(hist.getMeterNo());
            neo.setCustNo(old.getCustNo());
            neo.setCaliber(hist.getCaliber() > 0 ? hist.getCaliber() : old.getCaliber());
            neo.setInstallDt(hist.getChangeDt());
            neo.setLastIdx(hist.getNewIdx());
            neo.setUseYn("Y");
            meterMapper.mergeMeter(neo);
        }

        countUp();
        log.info("계량기 교체 old={} new={} custNo={} regId={}",
                hist.getOldMeterNo(), hist.getMeterNo(), old.getCustNo(), hist.getRegId());
    }

    private synchronized void countUp() {
        String key = todayKey();
        Integer count = CHANGE_COUNT.get(key);
        CHANGE_COUNT.put(key, Integer.valueOf(count == null ? 1 : count.intValue() + 1));
    }

    private String todayKey() {
        return new java.text.SimpleDateFormat("yyyyMMdd").format(new Date());
    }
}
