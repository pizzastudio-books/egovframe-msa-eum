package kr.go.waterbill.reading;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import kr.go.waterbill.common.CodeService;
import kr.go.waterbill.sys.LoginUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 이상 검침 화면.
 *
 * 급증·급감·역주행·사용량 0 이 여기에 쌓인다. 담당자가 수용가에 전화해 확인하고 표시를 남긴다.
 * 확인하지 않아도 요금 산정은 그대로 돈다. 이 점 때문에 2016년에 이중 고지 민원이 있었다.
 */
@Controller
@RequestMapping("/reading")
public class ReadingErrorController {

    /** 이상 검침 코드 그룹 (10 누수 의심 · 20 역주행 · 30 급증 · 40 급감 · 50 사용량 0) */
    private static final String GRP_READ_ERROR = "READERR";

    @Resource
    private ReadingService readingService;

    @Resource
    private CodeService codeService;

    @RequestMapping("/error")
    public String errorList(ReadingSearchVO search, HttpSession session, Model model) {

        if (search.getReadYm() == null || search.getReadYm().length() == 0) {
            search.setReadYm(readingService.getDefaultYm(
                    new SimpleDateFormat("yyyyMM").format(new Date())));
        }
        LoginUser loginUser = (LoginUser) session.getAttribute("loginUser");
        if (loginUser != null && !loginUser.isAdmin()
                && loginUser.getAreaCd() != null && loginUser.getAreaCd().length() > 0) {
            search.setAreaCd(loginUser.getAreaCd());
        }

        List<ReadingErrorVO> errorList = readingService.getErrorList(search);
        model.addAttribute("search", search);
        model.addAttribute("errorList", errorList);
        model.addAttribute("errorTypeList", codeService.getCodeList(GRP_READ_ERROR));
        return "reading/error";
    }

    /** 담당자 확인 표시. 사용량을 고치지는 않는다. */
    @RequestMapping(value = "/error/confirm", method = RequestMethod.POST)
    public String confirm(@RequestParam("readYm") String readYm,
                          @RequestParam("custNo") String custNo,
                          @RequestParam("errorCd") String errorCd,
                          HttpSession session, RedirectAttributes redirect) {

        LoginUser loginUser = (LoginUser) session.getAttribute("loginUser");
        readingService.confirmError(readYm, custNo, errorCd, loginUser.getUserId());

        redirect.addFlashAttribute("message", custNo + " 건을 확인 처리했습니다.");
        redirect.addAttribute("readYm", readYm);
        return "redirect:/reading/error";
    }
}
