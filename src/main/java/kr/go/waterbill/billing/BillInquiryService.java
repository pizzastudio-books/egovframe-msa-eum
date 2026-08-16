package kr.go.waterbill.billing;

import java.util.List;
import javax.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 익명 요금 조회.
 *
 * 로그인 없이 들어온다. 고지서에 찍힌 열여섯 자리 번호와 성명 뒤 두 글자가 맞아야 한 건이
 * 나온다. 민원 창구 부담을 줄이려고 2018년에 열었다.
 *
 * 이름과 주소는 가려서 내보낸다. 13장 점검 대응에서 이 자리를 다시 본다.
 */
@Service
public class BillInquiryService {

    private static final Logger log = LoggerFactory.getLogger(BillInquiryService.class);

    /**
     * 고지서 번호 = 부과연월 여섯 자리 + 수용가번호 열 자리.
     * 수용가번호는 급수구역 두 자리에 일련번호 여덟 자리다. 2013년에 정한 규칙이라 못 바꾼다.
     */
    private static final int NOTICE_NO_LENGTH = 16;

    @Resource
    private BillMapper billMapper;

    public BillVO findByNoticeNo(String noticeNo, String custNmTail) {
        if (noticeNo == null || noticeNo.trim().length() != NOTICE_NO_LENGTH) {
            throw new IllegalArgumentException("고지서 번호는 열여섯 자리다");
        }
        if (custNmTail == null || custNmTail.trim().length() < 2) {
            throw new IllegalArgumentException("이름 뒤 두 글자를 넣어야 한다");
        }

        String value = noticeNo.trim();
        String billYm = value.substring(0, 6);
        String custNo = value.substring(6);

        BillVO bill = billMapper.selectBillForInquiry(billYm, custNo, custNmTail.trim());
        if (bill == null) {
            log.info("익명 조회에서 못 찾았다 noticeNo={}", value);
            return null;
        }
        bill.setCustNm(maskName(bill.getCustNm()));
        bill.setFullAddr(maskAddr(bill.getFullAddr()));
        return bill;
    }

    public List<BillStepVO> getStepList(String billYm, String custNo) {
        return billMapper.selectBillStepList(billYm, custNo);
    }

    public List<BillDetailVO> getDetailList(String billYm, String custNo) {
        return billMapper.selectBillDetailList(billYm, custNo);
    }

    /** 홍길동 → 홍*동. 두 글자면 가운데가 없으니 뒤를 가린다. */
    private String maskName(String name) {
        if (name == null || name.length() < 2) {
            return name;
        }
        if (name.length() == 2) {
            return name.substring(0, 1) + "*";
        }
        StringBuilder buffer = new StringBuilder();
        buffer.append(name.substring(0, 1));
        for (int i = 1; i < name.length() - 1; i++) {
            buffer.append("*");
        }
        buffer.append(name.substring(name.length() - 1));
        return buffer.toString();
    }

    /** 상세주소는 통째로 가린다. 도로명까지만 보여 준다. */
    private String maskAddr(String addr) {
        if (addr == null) {
            return null;
        }
        int index = addr.indexOf(' ', 10);
        if (index < 0) {
            return addr;
        }
        return addr.substring(0, index) + " ***";
    }
}
