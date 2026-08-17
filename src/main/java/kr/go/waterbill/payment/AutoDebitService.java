package kr.go.waterbill.payment;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import javax.annotation.Resource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 자동이체 청구와 결과 처리.
 *
 * 매달 납기 나흘 전에 청구 파일을 만들어 금융결제원에 보내고, 이틀 뒤에 결과를 받는다.
 * 결과 코드는 정상·잔액부족·계좌오류 셋이다. 정상만 수납으로 넣는다.
 */
@Service
public class AutoDebitService {

    private static final Logger log = LoggerFactory.getLogger(AutoDebitService.class);

    /**
     * 청구 파일을 쌓는 경로.
     *
     * 서버 로컬 디스크다. 코드에 문자열로 박혀 있어서 경로를 바꾸려면 다시 빌드해야 한다.
     * 컨테이너에 넣으면 파일이 사라진다. 3장과 10장에서 다룬다.
     */
    private static final String ATTACH_DIR = "/data/attach";

    @Resource
    private AutoDebitMapper autoDebitMapper;

    @Resource
    private PaymentService paymentService;

    /**
     * 자기 자신을 빈으로 받는다. 같은 객체 안에서 그냥 부르면 프록시를 안 거쳐
     * 전파 속성이 안 걸린다. 스프링 4.3 에는 @Transactional 을 자기 호출에
     * 적용하는 방법이 이것뿐이다.
     */
    @Autowired
    @Lazy
    private AutoDebitService self;

    @Resource
    private KftcFileClient kftcClient;

    public List<AutoDebitReqVO> getRequestList(String billYm) {
        return autoDebitMapper.selectRequestList(billYm);
    }

    public List<AutoDebitResVO> getResultList(long reqSeq) {
        return autoDebitMapper.selectResultList(reqSeq);
    }

    /**
     * 청구 파일 만들기.
     *
     * 은행 서식이 고정길이다. 수용가번호 12, 은행코드 3, 계좌번호 30, 예금주 30,
     * 금액 12 자리다. 금액은 왼쪽을 0으로 채운다.
     */
    @Transactional
    public long makeRequestFile(String billYm) {
        List<AutoDebitVO> targets = autoDebitMapper.selectDebitTargetList(billYm);
        if (targets.isEmpty()) {
            log.info("자동이체 청구 대상이 없다. 고지연월={}", billYm);
            return 0L;
        }

        String dir = ATTACH_DIR + "/kftc/" + billYm;
        String filePath = dir + "/debit_req_" + billYm + ".txt";

        BigDecimal sumAmt = BigDecimal.ZERO;
        Writer writer = null;
        try {
            File dirFile = new File(dir);
            if (!dirFile.exists()) {
                dirFile.mkdirs();
            }
            // 상대 기관 서식이 EUC-KR 고정이다.
            writer = new OutputStreamWriter(new FileOutputStream(filePath), "EUC-KR");

            for (int i = 0; i < targets.size(); i++) {
                AutoDebitVO target = targets.get(i);
                BigDecimal amt = target.getTotalAmt() == null
                        ? BigDecimal.ZERO : target.getTotalAmt();
                sumAmt = sumAmt.add(amt);

                writer.write(rpad(target.getCustNo(), 12));
                writer.write(rpad(target.getBankCd(), 3));
                writer.write(rpad(target.getAccountNo(), 30));
                writer.write(rpad(target.getHolderNm(), 30));
                writer.write(lpadZero(amt, 12));
                writer.write("\r\n");
            }
            writer.flush();
        } catch (Exception e) {
            // 예외를 삼키고 로그만 남긴다. 파일이 안 만들어져도 배치는 정상 종료로 끝난다.
            log.error("자동이체 청구 파일 생성 실패. 경로=" + filePath, e);
            return 0L;
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (Exception e) {
                    log.warn("청구 파일 닫기 실패", e);
                }
            }
        }

        AutoDebitReqVO req = new AutoDebitReqVO();
        req.setBillYm(billYm);
        req.setReqDt(new Date());
        req.setReqCnt(targets.size());
        req.setReqAmt(sumAmt);
        req.setFilePath(filePath);
        req.setSendYn("N");
        autoDebitMapper.insertRequest(req);

        log.info("자동이체 청구 파일 생성. 고지연월={} 건수={} 금액={} 경로={}",
                new Object[] { billYm, Integer.valueOf(targets.size()), sumAmt, filePath });
        return req.getReqSeq().longValue();
    }

    /** 만든 파일을 금융결제원으로 보낸다. */
    @Transactional
    public boolean sendRequest(long reqSeq) {
        AutoDebitReqVO req = autoDebitMapper.selectRequest(reqSeq);
        if (req == null || "Y".equals(req.getSendYn())) {
            return false;
        }
        boolean sent = kftcClient.sendRequestFile(req.getFilePath(), req.getBillYm());
        if (sent) {
            autoDebitMapper.updateRequestSend(reqSeq);
        }
        return sent;
    }

    /**
     * 결과 받기.
     *
     * 레코드 하나가 한 행이고 수용가번호,결과코드,금액 순서다.
     * 결과 코드가 10 이면 수납으로 넣는다. 20 잔액부족과 30 계좌오류는 미납으로 남는다.
     */
    /**
     * 수납 한 건을 자기 트랜잭션에서 넣는다. 19.1절에서 넣었다.
     *
     * 전파 속성을 REQUIRES_NEW 로 준다. 바깥 트랜잭션을 잠시 미루고 새 트랜잭션을
     * 연다. 이 건이 실패하면 이 건만 되돌아가고 바깥에는 되돌림 표시가 안 남는다.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registerOne(PaymentVO payment) {
        paymentService.register(payment, "BATCH");
    }

    @Transactional
    public int receiveResult(long reqSeq) {
        AutoDebitReqVO req = autoDebitMapper.selectRequest(reqSeq);
        if (req == null) {
            return 0;
        }
        String text = kftcClient.receiveResult(reqSeq);
        if (text == null) {
            log.error("자동이체 결과를 받지 못했다. 청구번호={}", Long.valueOf(reqSeq));
            return 0;
        }

        String[] lines = text.split("\n");
        int paidCount = 0;
        int failCount = 0;
        for (int i = 0; i < lines.length; i++) {
            String record = lines[i].trim();
            if (record.length() == 0) {
                continue;
            }
            String[] cols = record.split(",");
            if (cols.length < 3) {
                log.warn("자동이체 결과 서식이 맞지 않는다. 레코드={}", record);
                continue;
            }

            AutoDebitResVO res = new AutoDebitResVO();
            res.setReqSeq(Long.valueOf(reqSeq));
            res.setCustNo(cols[0].trim());
            res.setResCd(cols[1].trim());
            res.setResAmt(new BigDecimal(cols[2].trim()));
            res.setResDt(new Date());
            autoDebitMapper.insertResult(res);

            if (!"10".equals(res.getResCd())) {
                continue;
            }
            try {
                PaymentVO payment = new PaymentVO();
                payment.setBillYm(req.getBillYm());
                payment.setCustNo(res.getCustNo());
                payment.setPayDt(res.getResDt());
                payment.setPayAmt(res.getResAmt());
                payment.setPayWayCd("10");
                payment.setKftcSeq(reqSeq + "-" + res.getCustNo());
                // 건별로 트랜잭션을 따로 연다. 한 건이 실패해도 그 건만 되돌아간다.
                // 19.1절에서 이 호출이 바깥 트랜잭션에 참여해 그날 결과 전체를
                // 되돌리는 것을 확인했다.
                self.registerOne(payment);
                paidCount++;
            } catch (Exception e) {
                // 한 건이 실패해도 나머지를 계속 처리한다. 실패한 건은 로그에 남고,
                // 19.5절 점검 배치가 다음 날 새벽에 목록으로 올린다.
                failCount++;
                log.error("자동이체 수납 등록 실패. 수용가=" + res.getCustNo(), e);
            }
        }

        log.info("자동이체 결과 처리. 청구번호={} 수납={}건 실패={}건",
                new Object[] { Long.valueOf(reqSeq), Integer.valueOf(paidCount),
                        Integer.valueOf(failCount) });
        return paidCount;
    }

    private String rpad(String value, int len) {
        StringBuilder sb = new StringBuilder(value == null ? "" : value);
        while (sb.length() < len) {
            sb.append(' ');
        }
        return sb.substring(0, len);
    }

    private String lpadZero(BigDecimal amt, int len) {
        StringBuilder sb = new StringBuilder(amt.setScale(0, BigDecimal.ROUND_DOWN).toString());
        while (sb.length() < len) {
            sb.insert(0, '0');
        }
        return sb.substring(0, len);
    }
}
