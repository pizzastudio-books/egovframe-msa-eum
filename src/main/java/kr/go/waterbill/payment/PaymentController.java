package kr.go.waterbill.payment;

import java.util.List;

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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import kr.go.waterbill.common.CodeService;
import kr.go.waterbill.sys.LoginUser;

/** 수납 화면. */
@Controller
@RequestMapping("/payment")
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);

    @Resource
    private PaymentService paymentService;

    @Resource
    private AutoDebitService autoDebitService;

    @Resource
    private CodeService codeService;

    /**
     * 수납 목록.
     *
     * 조회 조건을 세션에 담아 둔다. 등록 화면에 들어갔다 돌아와도 조건이 남아 있게 하려고
     * 2014년에 이렇게 했다. 프로세스가 2개가 되면 조건이 왔다 갔다 한다. 10장에서 다룬다.
     */
    @RequestMapping("/list")
    public String list(PaymentSearchVO search,
                       @RequestParam(value = "sortColumn", required = false) String sortColumn,
                       HttpServletRequest request, Model model) {

        // TODO 점검 지적 사항
        // 화면에서 넘어온 정렬 컬럼을 그대로 매퍼에 넘긴다. 매퍼에서 문자열로 치환한다.
        // 감리에서 SQL 삽입 가능으로 지적받았다. 13장 점검 대응에서 다룬다.
        if (sortColumn != null && sortColumn.length() > 0) {
            search.setSortColumn(sortColumn);
        }

        HttpSession session = request.getSession(true);
        session.setAttribute("paymentSearch", search);

        List<PaymentVO> list = paymentService.getPaymentList(search);
        model.addAttribute("list", list);
        model.addAttribute("search", search);
        model.addAttribute("payWayList", codeService.getCodeList("PAYWAY"));
        return "payment/list";
    }

    /** 수납 등록 화면. 고지연월과 수용가번호로 고지를 찾아 보여 준다. */
    @RequestMapping("/form")
    public String form(@RequestParam(value = "billYm", required = false) String billYm,
                       @RequestParam(value = "custNo", required = false) String custNo,
                       Model model) {

        if (billYm != null && custNo != null) {
            PaymentVO bill = paymentService.getBillForPay(billYm, custNo);
            if (bill == null) {
                model.addAttribute("message", "고지 내역이 없습니다.");
            } else {
                model.addAttribute("bill", bill);
                model.addAttribute("payList", paymentService.getPaymentByBill(billYm, custNo));
            }
        }
        model.addAttribute("billYm", billYm);
        model.addAttribute("custNo", custNo);
        model.addAttribute("payWayList", codeService.getCodeList("PAYWAY"));
        return "payment/form";
    }

    /** 수납 등록. 고지 상태와 미납 상태가 이 요청 하나로 함께 바뀐다. */
    @RequestMapping(value = "/save", method = RequestMethod.POST)
    public String save(PaymentVO payment, HttpServletRequest request,
                       RedirectAttributes redirect) {

        LoginUser loginUser = (LoginUser) request.getSession(true).getAttribute("loginUser");
        String regId = loginUser == null ? "UNKNOWN" : loginUser.getUserId();

        try {
            long paySeq = paymentService.register(payment, regId);
            redirect.addFlashAttribute("message", "수납 처리했습니다. 수납번호 " + paySeq);
        } catch (IllegalStateException e) {
            log.warn("수납 등록 거부. 고지연월={} 수용가={} 사유={}",
                    new Object[] { payment.getBillYm(), payment.getCustNo(), e.getMessage() });
            redirect.addFlashAttribute("message", e.getMessage());
            redirect.addAttribute("billYm", payment.getBillYm());
            redirect.addAttribute("custNo", payment.getCustNo());
            return "redirect:/payment/form";
        }
        return "redirect:/payment/list";
    }

    /** 수납 취소 화면. */
    @RequestMapping(value = "/cancel", method = RequestMethod.GET)
    public String cancelForm(@RequestParam("paySeq") long paySeq, Model model) {
        PaymentVO payment = paymentService.getPayment(paySeq);
        if (payment == null) {
            model.addAttribute("message", "수납 내역이 없습니다.");
        }
        model.addAttribute("payment", payment);
        model.addAttribute("reasonList", codeService.getCodeList("PAYCANC"));
        return "payment/cancel";
    }

    /** 수납 취소. 고지를 미납으로 되돌리고 미납을 되살린다. */
    @RequestMapping(value = "/cancel", method = RequestMethod.POST)
    public String cancel(PaymentCancelVO cancel, HttpServletRequest request,
                         RedirectAttributes redirect) {

        LoginUser loginUser = (LoginUser) request.getSession(true).getAttribute("loginUser");
        String regId = loginUser == null ? "UNKNOWN" : loginUser.getUserId();

        try {
            paymentService.cancel(cancel, regId);
            redirect.addFlashAttribute("message", "수납을 취소했습니다.");
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("message", e.getMessage());
            redirect.addAttribute("paySeq", cancel.getPaySeq());
            return "redirect:/payment/cancel";
        }
        return "redirect:/payment/list";
    }

    /** 자동이체 청구 파일 만들기. 배치가 실패한 날 수납 담당이 수동으로 실행한다. */
    @RequestMapping(value = "/autodebit/make", method = RequestMethod.POST)
    public String makeAutoDebit(@RequestParam("billYm") String billYm,
                                RedirectAttributes redirect) {

        long reqSeq = autoDebitService.makeRequestFile(billYm);
        if (reqSeq == 0L) {
            redirect.addFlashAttribute("message", "청구 대상이 없거나 파일을 만들지 못했습니다.");
        } else {
            autoDebitService.sendRequest(reqSeq);
            redirect.addFlashAttribute("message", "자동이체 청구를 보냈습니다. 청구번호 " + reqSeq);
        }
        return "redirect:/payment/list";
    }

    /** 자동이체 결과 받기. 정상 건은 수납으로 들어간다. */
    @RequestMapping(value = "/autodebit/receive", method = RequestMethod.POST)
    public String receiveAutoDebit(@RequestParam("reqSeq") long reqSeq,
                                   RedirectAttributes redirect) {

        int paidCount = autoDebitService.receiveResult(reqSeq);
        redirect.addFlashAttribute("message", "자동이체 결과를 받았습니다. 수납 " + paidCount + "건");
        return "redirect:/payment/list";
    }
}
