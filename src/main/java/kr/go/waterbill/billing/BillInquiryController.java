package kr.go.waterbill.billing;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 익명 요금 조회 화면.
 *
 * LoginFilter 가 /bill/inquiry 를 익명으로 열어 두었다. 고지서를 받은 수용가가 로그인
 * 없이 자기 요금을 확인한다.
 */
@Controller
@RequestMapping("/bill/inquiry")
public class BillInquiryController {

    private static final Logger log = LoggerFactory.getLogger(BillInquiryController.class);

    /** 세션 하나에서 열 번까지만 조회하게 했다. 번호를 하나씩 바꿔 넣는 것을 막으려는 것이다. */
    private static final int MAX_INQUIRY = 10;

    @Resource
    private BillInquiryService billInquiryService;

    @RequestMapping(method = RequestMethod.GET)
    public String form() {
        return "billing/inquiry";
    }

    @RequestMapping(method = RequestMethod.POST)
    public String search(@RequestParam("noticeNo") String noticeNo,
                         @RequestParam("custNmTail") String custNmTail,
                         HttpServletRequest request,
                         Model model) {

        model.addAttribute("noticeNo", noticeNo);

        // 조회 횟수를 세션에 담는다. 톰캣 메모리 세션이라 프로세스가 둘이면 프로세스마다
        // 열 번씩 된다. 서버를 다시 실행하면 횟수도 사라진다. 10장에서 이 문제를 다룬다.
        HttpSession session = request.getSession(true);
        Integer count = (Integer) session.getAttribute("inquiryCount");
        int next = (count == null ? 0 : count.intValue()) + 1;
        session.setAttribute("inquiryCount", Integer.valueOf(next));
        if (next > MAX_INQUIRY) {
            model.addAttribute("message", "조회 횟수를 넘었습니다. 잠시 뒤에 다시 조회할 수 있습니다.");
            return "billing/inquiry";
        }

        try {
            BillVO bill = billInquiryService.findByNoticeNo(noticeNo, custNmTail);
            if (bill == null) {
                model.addAttribute("message", "고지서 번호나 이름이 맞지 않습니다.");
                return "billing/inquiry";
            }
            model.addAttribute("bill", bill);
            model.addAttribute("stepList",
                    billInquiryService.getStepList(bill.getBillYm(), bill.getCustNo()));
            model.addAttribute("detailList",
                    billInquiryService.getDetailList(bill.getBillYm(), bill.getCustNo()));

        } catch (IllegalArgumentException e) {
            log.info("익명 조회 입력이 맞지 않는다: {}", e.getMessage());
            model.addAttribute("message", e.getMessage());
        }
        return "billing/inquiry";
    }
}
