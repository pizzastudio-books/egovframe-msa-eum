package kr.go.waterbill.arrear;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.annotation.Resource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kr.go.waterbill.external.SmsClient;

/**
 * 미납·가산금·독촉.
 *
 * 가산금은 납부 마감일이 지난 다음 달부터 한 달에 1.2퍼센트를 더한다. 상한은 60개월이다.
 * 조례가 바뀔 때마다 요율을 고쳤는데, 지난 요율로 계산한 건을 다시 계산하면 금액이 달라진다.
 * 그래서 월마다 tb_arrear_interest 에 행을 남겨 산출 근거를 보관한다.
 */
@Service
public class ArrearService {

    private static final Logger log = LoggerFactory.getLogger(ArrearService.class);

    /** 월 가산금 요율. 퍼센트다. */
    private static final BigDecimal MONTH_RATE = new BigDecimal("1.200");

    /** 가산금 상한. 60개월이 지나면 더 더하지 않는다. */
    private static final int MAX_MONTH = 60;

    @Resource
    private ArrearMapper arrearMapper;

    /** 문자 발송은 연계 쪽 공통 모듈을 쓴다. 발송 이력이 tb_sms_log 에 남는다. */
    @Resource
    private SmsClient smsClient;

    /* ── 조회 ────────────────────────────────────────────────── */

    public List<ArrearVO> getArrearList(ArrearSearchVO search) {
        search.setTotalCount(arrearMapper.selectArrearCount(search));
        return arrearMapper.selectArrearList(search);
    }

    public ArrearVO getArrear(String billYm, String custNo) {
        return arrearMapper.selectArrear(billYm, custNo);
    }

    public List<ArrearVO> getArrearByCust(String custNo) {
        return arrearMapper.selectArrearByCust(custNo);
    }

    public List<ArrearInterestVO> getInterestList(String billYm, String custNo) {
        return arrearMapper.selectInterestList(billYm, custNo);
    }

    /* ── 수납·취소에 따른 미납 처리 ──────────────────────────── */

    /**
     * 수납되면 미납을 완납으로 바꾼다.
     *
     * 수납 트랜잭션 안에서 불린다. 19장에서 수납을 분리하면 이 호출이 서비스 경계를
     * 넘어가고, 한 트랜잭션으로 처리하던 것이 끊긴다.
     */
    @Transactional
    public void clear(String billYm, String custNo) {
        ArrearVO arrear = arrearMapper.selectArrear(billYm, custNo);
        if (arrear == null) {
            return;
        }
        arrearMapper.updateArrearStat(billYm, custNo, "40");
    }

    /**
     * 수납을 취소하면 미납을 되살린다.
     *
     * 미납 행이 남아 있으면 상태만 되돌리고, 지워졌으면 다시 넣는다.
     * 가산금은 취소한 달에 다시 계산한다. 이미 쌓인 가산금 내역은 지우고 새로 쌓는다.
     */
    @Transactional
    public void restore(String billYm, String custNo, BigDecimal arrearAmt, Date dueDt) {
        ArrearVO arrear = arrearMapper.selectArrear(billYm, custNo);
        if (arrear == null) {
            arrear = new ArrearVO();
            arrear.setBillYm(billYm);
            arrear.setCustNo(custNo);
            arrear.setArrearAmt(arrearAmt);
            arrear.setInterestAmt(BigDecimal.ZERO);
            arrear.setOverMonth(overMonth(dueDt, currentYm()));
            arrear.setStatCd("10");
            arrearMapper.mergeArrear(arrear);
        } else {
            arrearMapper.updateArrearStat(billYm, custNo, "10");
        }
        arrearMapper.deleteInterest(billYm, custNo);
        calcInterestOne(billYm, custNo, arrearAmt, dueDt, currentYm());
    }

    /* ── 미납 생성 ───────────────────────────────────────────── */

    /**
     * 마감일이 지난 고지를 미납으로 넣는다. 매월 1일 배치가 부른다.
     *
     * 이미 미납으로 들어와 있으면 금액만 다시 채운다. 요금 조정으로 금액이 바뀌는 일이 있다.
     */
    @Transactional
    public int makeArrear(String baseYm) {
        int count = arrearMapper.mergeArrearFromBill(baseYm);
        log.info("미납 생성. 기준연월={} 반영={}건", baseYm, Integer.valueOf(count));
        return count;
    }

    /* ── 가산금 ──────────────────────────────────────────────── */

    /**
     * 가산금 계산. 매월 1일 새벽에 배치가 부른다.
     *
     * 대상은 마감일이 지났고 아직 정리되지 않은 미납이다. 계산 월마다 행을 하나 넣고,
     * tb_arrear 의 합계와 밀린 달 수를 다시 채운다. 같은 달에 두 번 돌려도 행은 하나다.
     */
    @Transactional
    public int calcInterest(String calcYm) {
        List<ArrearVO> targets = arrearMapper.selectInterestTargetList(calcYm);
        int count = 0;
        for (int i = 0; i < targets.size(); i++) {
            ArrearVO arrear = targets.get(i);
            boolean added = calcInterestOne(arrear.getBillYm(), arrear.getCustNo(),
                    arrear.getArrearAmt(), arrear.getDueDt(), calcYm);
            if (added) {
                count++;
            }
        }
        log.info("가산금 계산 완료. 계산월={} 대상={}건 반영={}건", calcYm, targets.size(), count);
        return count;
    }

    private boolean calcInterestOne(String billYm, String custNo,
                                    BigDecimal arrearAmt, Date dueDt, String calcYm) {
        int over = overMonth(dueDt, calcYm);
        if (over <= 0) {
            return false;
        }
        int applyMonth = over > MAX_MONTH ? MAX_MONTH : over;

        if (over <= MAX_MONTH) {
            BigDecimal base = arrearAmt == null ? BigDecimal.ZERO : arrearAmt;

            ArrearInterestVO interest = new ArrearInterestVO();
            interest.setBillYm(billYm);
            interest.setCustNo(custNo);
            interest.setCalcYm(calcYm);
            interest.setBaseAmt(base);
            interest.setRate(MONTH_RATE);
            interest.setInterestAmt(monthInterest(base));
            arrearMapper.insertInterest(interest);
        }
        arrearMapper.updateArrearInterest(billYm, custNo, applyMonth);
        return over <= MAX_MONTH;
    }

    /** 한 달치 가산금. 10원 미만은 버린다. 조례에 그렇게 되어 있다. */
    private BigDecimal monthInterest(BigDecimal base) {
        BigDecimal amt = base.multiply(MONTH_RATE).divide(new BigDecimal("100"));
        return amt.setScale(-1, BigDecimal.ROUND_DOWN).setScale(0);
    }

    /** 마감일 다음 달부터 계산월까지 몇 달인가. */
    private int overMonth(Date dueDt, String calcYm) {
        if (dueDt == null || calcYm == null || calcYm.length() < 6) {
            return 0;
        }
        Calendar due = Calendar.getInstance();
        due.setTime(dueDt);
        int dueMonths = due.get(Calendar.YEAR) * 12 + due.get(Calendar.MONTH);

        int calcYear = Integer.parseInt(calcYm.substring(0, 4));
        int calcMonth = Integer.parseInt(calcYm.substring(4, 6)) - 1;
        return (calcYear * 12 + calcMonth) - dueMonths;
    }

    private String currentYm() {
        Calendar now = Calendar.getInstance();
        return new java.text.SimpleDateFormat("yyyyMM").format(now.getTime());
    }

    /* ── 독촉 ────────────────────────────────────────────────── */

    /**
     * 독촉 대상을 뽑아 tb_arrear_notice 에 넣는다.
     *
     * 1차는 3개월, 2차는 6개월, 단수 예고는 12개월 이상 밀린 수용가다.
     * 수용가 한 사람의 미납을 합쳐 한 행으로 넣는다.
     */
    @Transactional
    public int makeNotice(String noticeCd, int overMonthFrom, String regId) {
        ArrearSearchVO search = new ArrearSearchVO();
        search.setNoticeCd(noticeCd);
        search.setOverMonthFrom(Integer.valueOf(overMonthFrom));

        List<ArrearNoticeVO> targets = arrearMapper.selectNoticeTargetList(search);
        for (int i = 0; i < targets.size(); i++) {
            ArrearNoticeVO notice = targets.get(i);
            notice.setNoticeDt(new Date());
            notice.setNoticeCd(noticeCd);
            notice.setSendYn("N");
            arrearMapper.insertNotice(notice);
        }
        log.info("독촉 대상 생성. 구분={} 대상={}건 처리자={}", noticeCd, targets.size(), regId);
        return targets.size();
    }

    public List<ArrearNoticeVO> getNoticeList(ArrearSearchVO search) {
        search.setTotalCount(arrearMapper.selectNoticeCount(search));
        return arrearMapper.selectNoticeList(search);
    }

    /**
     * 독촉 문자를 보낸다.
     *
     * 연계 쪽 SmsClient 를 그대로 부른다. 그쪽도 타임아웃이 없어서 문자 중계 서버가
     * 응답을 안 주면 이 스레드가 그대로 잡혀 있다. 발송 건수가 많은 날 화면이 함께
     * 느려진다. 17장에서 다룬다.
     *
     * 결과 코드가 00 일 때만 발송으로 표시한다. 실패한 건은 화면에서 다시 보낸다.
     */
    @Transactional
    public void sendNotice(long noticeSeq) {
        ArrearNoticeVO notice = arrearMapper.selectNotice(noticeSeq);
        if (notice == null || "Y".equals(notice.getSendYn())) {
            return;
        }
        if (notice.getMobileNo() == null || notice.getMobileNo().length() == 0) {
            log.warn("휴대전화 번호가 없어 독촉 문자를 보내지 못했다. 독촉번호={}",
                    Long.valueOf(noticeSeq));
            return;
        }
        String msg = notice.getCustNm() + " 님, 상수도 요금 "
                + kr.go.waterbill.payment.DisplayUtil.amount(notice.getTotalAmt())
                + "원이 미납되었습니다. 납부 부탁드립니다.";

        String resultCd = smsClient.send(notice.getCustNo(), notice.getMobileNo(), msg);
        if ("00".equals(resultCd)) {
            arrearMapper.updateNoticeSend(noticeSeq);
        } else {
            log.error("독촉 문자 발송 실패. 독촉번호={} 결과코드={}",
                    Long.valueOf(noticeSeq), resultCd);
        }
    }
}
