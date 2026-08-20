package kr.go.waterbill.arrear;

import java.util.List;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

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

/** 미납 화면. */
@Controller
@RequestMapping("/arrear")
public class ArrearController {

    private static final Logger log = LoggerFactory.getLogger(ArrearController.class);

    @Resource
    private ArrearService arrearService;

    @Resource
    private CodeService codeService;

    /** 미납 목록. 몇 달 밀렸는지와 가산금이 얼마인지 보여 준다. */
    @RequestMapping("/list")
    public String list(ArrearSearchVO search, Model model) {
        if (search.getStatCd() == null || search.getStatCd().length() == 0) {
            search.setStatCd("10");
        }
        List<ArrearVO> list = arrearService.getArrearList(search);
        model.addAttribute("list", list);
        model.addAttribute("search", search);
        model.addAttribute("statList", codeService.getCodeList("ARREAR"));
        return "arrear/list";
    }

    /** 가산금 산출 내역. 목록에서 금액을 누르면 월별 계산 내역을 펼친다. */
    @RequestMapping("/interest")
    public String interest(@RequestParam("billYm") String billYm,
                           @RequestParam("custNo") String custNo,
                           ArrearSearchVO search, Model model) {

        model.addAttribute("arrear", arrearService.getArrear(billYm, custNo));
        model.addAttribute("interestList", arrearService.getInterestList(billYm, custNo));
        model.addAttribute("list", arrearService.getArrearList(search));
        model.addAttribute("search", search);
        model.addAttribute("statList", codeService.getCodeList("ARREAR"));
        return "arrear/list";
    }

    /** 독촉 목록. 1차·2차·단수 예고를 함께 본다. */
    @RequestMapping("/notice")
    public String notice(ArrearSearchVO search, Model model) {
        List<ArrearNoticeVO> list = arrearService.getNoticeList(search);
        model.addAttribute("list", list);
        model.addAttribute("search", search);
        model.addAttribute("noticeList", codeService.getCodeList("NOTICE"));
        return "arrear/notice";
    }

    /**
     * 독촉 대상 만들기.
     *
     * 밀린 달 수로 대상을 뽑는다. 1차는 3개월, 2차는 6개월, 단수 예고는 12개월이다.
     */
    @RequestMapping(value = "/notice/make", method = RequestMethod.POST)
    public String makeNotice(@RequestParam("noticeCd") String noticeCd,
                             @RequestParam("overMonthFrom") int overMonthFrom,
                             HttpServletRequest request, RedirectAttributes redirect) {

        LoginUser loginUser = (LoginUser) request.getSession(true).getAttribute("loginUser");
        String regId = loginUser == null ? "UNKNOWN" : loginUser.getUserId();

        int count = arrearService.makeNotice(noticeCd, overMonthFrom, regId);
        redirect.addFlashAttribute("message", "독촉 대상 " + count + "건을 만들었습니다.");
        return "redirect:/arrear/notice";
    }

    /** 독촉 문자 보내기. 발송에 실패해도 화면에는 실패가 안 나온다. */
    @RequestMapping(value = "/notice/send", method = RequestMethod.POST)
    public String sendNotice(@RequestParam("noticeSeq") long noticeSeq,
                             RedirectAttributes redirect) {

        arrearService.sendNotice(noticeSeq);
        redirect.addFlashAttribute("message", "독촉 문자를 보냈습니다.");
        return "redirect:/arrear/notice";
    }

    /** 가산금 다시 계산. 요금 조정이 있었던 달에 수납 담당이 수동으로 실행한다. */
    @RequestMapping(value = "/interest/calc", method = RequestMethod.POST)
    public String calcInterest(@RequestParam("calcYm") String calcYm,
                               RedirectAttributes redirect) {

        int count = arrearService.calcInterest(calcYm);
        log.info("가산금 재계산 요청. 계산월={} 반영={}건", calcYm, Integer.valueOf(count));
        redirect.addFlashAttribute("message", "가산금 " + count + "건을 다시 계산했습니다.");
        return "redirect:/arrear/list";
    }
}
