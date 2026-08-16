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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import kr.go.waterbill.common.CodeService;
import kr.go.waterbill.common.Paging;
import kr.go.waterbill.sys.LoginUser;

/**
 * 요금 부과 화면.
 *
 * 부과 담당자가 쓴다. 로그인해야 들어온다.
 */
@Controller
@RequestMapping("/billing")
public class BillingController {

    private static final Logger log = LoggerFactory.getLogger(BillingController.class);

    @Resource
    private BillingService billingService;

    @Resource
    private CodeService codeService;

    @RequestMapping("/list")
    public String list(BillSearchVO search, Paging paging, Model model) {
        // TODO 점검 지적 사항
        // 정렬 컬럼을 화면에서 받아 그대로 넘긴다. 매퍼에서 ${} 로 들어간다.
        model.addAttribute("billList", billingService.getBillList(search, paging));
        model.addAttribute("search", search);
        model.addAttribute("paging", paging);
        model.addAttribute("payStatList", codeService.getCodeList("PAYSTAT"));
        return "billing/list";
    }

    @RequestMapping("/detail")
    public String detail(@RequestParam("billYm") String billYm,
                         @RequestParam("custNo") String custNo,
                         Model model) {

        model.addAttribute("bill", billingService.getBill(billYm, custNo));
        model.addAttribute("stepList", billingService.getStepList(billYm, custNo));
        model.addAttribute("detailList", billingService.getDetailList(billYm, custNo));
        model.addAttribute("adjustList", billingService.getAdjustList(billYm, custNo));
        return "billing/detail";
    }

    /**
     * 구역 하나를 부과한다. 화면에서 누르면 그 자리에서 돌아간다.
     *
     * 수용가 수천 건을 한 요청에서 처리한다. 구역이 크면 화면이 한참 응답하지 않는다.
     * 담당자들은 점심시간에 누른다.
     */
    @RequestMapping(value = "/calc", method = RequestMethod.POST)
    public String calc(@RequestParam("billYm") String billYm,
                       @RequestParam("areaCd") String areaCd,
                       HttpServletRequest request,
                       RedirectAttributes redirect) {

        LoginUser loginUser = currentUser(request);
        try {
            int count = billingService.calculateArea(billYm, areaCd, loginUser.getUserId());
            redirect.addFlashAttribute("message", count + "건을 부과했습니다.");
        } catch (IllegalStateException e) {
            log.warn("부과를 하지 못했다 billYm=" + billYm + " areaCd=" + areaCd, e);
            redirect.addFlashAttribute("message", e.getMessage());
        }
        return "redirect:/billing/list?billYm=" + billYm + "&areaCd=" + areaCd;
    }

    @RequestMapping(value = "/adjust", method = RequestMethod.GET)
    public String adjustForm(@RequestParam("billYm") String billYm,
                             @RequestParam("custNo") String custNo,
                             Model model) {

        model.addAttribute("bill", billingService.getBill(billYm, custNo));
        model.addAttribute("adjustList", billingService.getAdjustList(billYm, custNo));
        model.addAttribute("adjustCdList", codeService.getCodeList("ADJUST"));
        return "billing/adjust";
    }

    @RequestMapping(value = "/adjust", method = RequestMethod.POST)
    public String adjust(BillAdjustVO adjust, HttpServletRequest request, Model model) {
        LoginUser loginUser = currentUser(request);
        adjust.setRegId(loginUser.getUserId());
        billingService.addAdjust(adjust);
        return "redirect:/billing/detail?billYm=" + adjust.getBillYm()
                + "&custNo=" + adjust.getCustNo();
    }

    /** 한 건만 다시 부과한다. */
    @RequestMapping(value = "/recalc", method = RequestMethod.POST)
    public String recalc(@RequestParam("billYm") String billYm,
                         @RequestParam("custNo") String custNo) {

        billingService.recalculate(billYm, custNo);
        return "redirect:/billing/detail?billYm=" + billYm + "&custNo=" + custNo;
    }

    private LoginUser currentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        LoginUser loginUser = session == null
                ? null : (LoginUser) session.getAttribute("loginUser");
        if (loginUser == null) {
            throw new IllegalStateException("로그인 정보가 없다");
        }
        return loginUser;
    }
}
