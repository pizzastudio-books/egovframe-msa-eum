package kr.go.waterbill.notice;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kr.go.waterbill.common.Paging;
import kr.go.waterbill.external.SmsClient;

/**
 * 고지서 만들기와 발송.
 *
 * 만드는 차례는 이렇다.
 *   1. 부과 내역을 읽는다 (tb_bill · tb_bill_detail)
 *   2. PDF 를 만들어 /data/attach/bill 아래에 쓴다
 *   3. 전자서명 값을 받는다
 *   4. tb_bill_notice 에 경로와 서명 값을 남긴다
 */
@Service
public class NoticeService {

    private static final Logger log = LoggerFactory.getLogger(NoticeService.class);

    /** 한 번에 발송하는 개수. 문자 연계가 이보다 많이 받지 못한다. */
    private static final int SEND_UNIT = 500;

    @Resource
    private NoticeMapper noticeMapper;

    @Resource
    private BillPdfService billPdfService;

    @Resource
    private SignService signService;

    @Resource
    private SmsClient smsClient;

    /**
     * 일괄 작업이 어디까지 갔는지 프로세스 안 맵에 담는다.
     *
     * 화면에서 새로 고침을 누르면 이 값을 읽어 진행 상황을 보여 준다.
     * 서버가 한 대일 때 만든 방식이다. 파드가 둘이면 작업을 시작한 쪽에만 값이 있어
     * 다른 쪽에 걸린 새로 고침은 진행 상황을 못 찾는다. 10장에서 다룬다.
     */
    private final Map<String, String> progressMap = new HashMap<String, String>();

    public List<NoticeVO> getNoticeList(NoticeVO cond, Paging paging) {
        paging.setTotalCount(noticeMapper.selectListCount(cond));
        return noticeMapper.selectList(cond, paging);
    }

    public NoticeVO getNotice(String billYm, String custNo) {
        return noticeMapper.selectOne(billYm, custNo);
    }

    public List<NoticeItemVO> getItemList(String billYm, String custNo) {
        return noticeMapper.selectItemList(billYm, custNo);
    }

    public List<NoticeVO> getTargetList(String billYm) {
        return noticeMapper.selectTargetList(billYm);
    }

    /**
     * 고지서 한 건을 만든다.
     *
     * PDF 를 쓰는 것과 데이터베이스에 남기는 것이 한 트랜잭션 안에 같이 있다.
     * 트랜잭션이 되돌아가도 이미 쓴 파일은 그대로 남는다. 16장에서 다룬다.
     */
    @Transactional
    public String makeNotice(String billYm, String custNo) {

        NoticeVO notice = noticeMapper.selectOne(billYm, custNo);
        if (notice == null) {
            throw new IllegalStateException("부과 내역이 없습니다. " + billYm + " " + custNo);
        }

        List<NoticeItemVO> itemList = noticeMapper.selectItemList(billYm, custNo);
        String pdfPath = billPdfService.makePdf(notice, itemList);

        notice.setPdfPath(pdfPath);
        notice.setSendStatCd("10");
        if (notice.getSendTypeCd() == null) {
            notice.setSendTypeCd("10");
        }
        noticeMapper.mergeNotice(notice);
        noticeMapper.updatePdfPath(notice);

        String signValue = signService.sign(billYm, custNo, pdfPath);
        if (signValue != null) {
            notice.setSignValue(signValue);
            noticeMapper.updateSignValue(notice);
        }
        return pdfPath;
    }

    /**
     * 부과 연월 전체의 고지서를 만든다.
     *
     * 한 건이 실패해도 다음 건으로 넘어간다. 실패한 건은 로그에만 남는다.
     * 어느 수용가가 빠졌는지는 다음 달 민원이 들어와야 알게 된다.
     */
    public int makeNoticeAll(String billYm) {

        List<NoticeVO> targetList = noticeMapper.selectTargetList(billYm);
        int total = targetList.size();
        int okCnt = 0;

        log.info("고지서 일괄 생성을 시작합니다. 부과 연월 {} 대상 {} 건", billYm, total);
        for (int i = 0; i < total; i++) {
            NoticeVO target = targetList.get(i);
            try {
                makeNotice(billYm, target.getCustNo());
                okCnt++;
            } catch (Exception e) {
                // 지저분한 부분 — 예외를 삼키고 로그만 남긴다.
                log.error("고지서를 만들지 못했습니다. " + billYm + " " + target.getCustNo(), e);
            }
            progressMap.put(billYm, (i + 1) + "/" + total);
        }
        log.info("고지서 일괄 생성을 마쳤습니다. 부과 연월 {} 성공 {} 건", billYm, okCnt);
        return okCnt;
    }

    /** 문자로 고지 사실을 알린다. 문자에는 금액과 마감일만 넣는다. */
    @Transactional
    public String sendSms(String billYm, String custNo) {

        NoticeVO notice = noticeMapper.selectOne(billYm, custNo);
        if (notice == null) {
            throw new IllegalStateException("고지 내역이 없습니다. " + billYm + " " + custNo);
        }
        if (notice.getMobileNo() == null || notice.getMobileNo().length() == 0) {
            log.warn("휴대전화 번호가 없어 문자를 보내지 않습니다. {} {}", billYm, custNo);
            return "90";
        }

        String msg = "[상수도사업소] " + notice.getCustNm() + " 님, "
                + billYm.substring(0, 4) + "년 " + billYm.substring(4) + "월 수도요금 "
                + notice.getAmtText() + " 입니다. 납부 기한 "
                + formatDate(notice.getDueDt()) + " 까지.";

        String resultCd = smsClient.send(custNo, notice.getMobileNo(), msg);

        notice.setSendTypeCd("20");
        notice.setSendStatCd("00".equals(resultCd) ? "20" : "30");
        noticeMapper.updateSendResult(notice);
        return resultCd;
    }

    /**
     * 발송하지 않은 건을 한 번에 보낸다.
     * 한 번에 SEND_UNIT 건까지만 가져온다.
     */
    public int sendAll(String billYm) {

        List<NoticeVO> list = noticeMapper.selectNotSentList(billYm, SEND_UNIT);
        int total = list.size();
        int okCnt = 0;

        log.info("고지서 문자 발송을 시작합니다. 부과 연월 {} 대상 {} 건", billYm, total);
        for (int i = 0; i < total; i++) {
            NoticeVO notice = list.get(i);
            try {
                if ("00".equals(sendSms(billYm, notice.getCustNo()))) {
                    okCnt++;
                }
            } catch (Exception e) {
                // 지저분한 부분 — 한 건이 실패해도 다음 건으로 넘어간다.
                log.error("문자를 보내지 못했습니다. " + billYm + " " + notice.getCustNo(), e);
            }
            progressMap.put(billYm + "-SEND", (i + 1) + "/" + total);
        }
        log.info("고지서 문자 발송을 마쳤습니다. 부과 연월 {} 성공 {} 건", billYm, okCnt);
        return okCnt;
    }

    /** 진행 상황. 프로세스 안 맵에서 읽는다. */
    public String getProgress(String key) {
        String value = progressMap.get(key);
        if (value == null) {
            return "";
        }
        return value;
    }

    private String formatDate(java.util.Date date) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat("yyyy-MM-dd").format(date);
    }
}
