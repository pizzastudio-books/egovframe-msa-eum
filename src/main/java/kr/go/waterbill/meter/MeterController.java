package kr.go.waterbill.meter;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import kr.go.waterbill.common.CodeService;
import kr.go.waterbill.cust.CustService;
import kr.go.waterbill.sys.LoginUser;

@Controller
@RequestMapping("/meter")
public class MeterController {

    @Resource
    private MeterService meterService;

    @Resource
    private CodeService codeService;

    /** 급수구역 목록을 가져오려고 수용가 쪽 서비스를 그대로 쓴다. 13장에서 이 자리가 걸린다 */
    @Resource
    private CustService custService;

    @RequestMapping("/list")
    public String list(@ModelAttribute("search") MeterSearchVO search, Model model) {
        model.addAttribute("list", meterService.getMeterList(search));
        model.addAttribute("areaList", custService.getAreaList());
        model.addAttribute("todayChangeCount", meterService.getTodayChangeCount());
        return "meter/list";
    }

    @RequestMapping("/change")
    public String changeForm(@RequestParam("meterNo") String meterNo, Model model) {
        model.addAttribute("meter", meterService.getMeter(meterNo));
        model.addAttribute("histList", meterService.getHistList(meterNo));
        model.addAttribute("reasonList", codeService.getCodeList("MTRSN"));
        return "meter/change";
    }

    @RequestMapping(value = "/changeSave", method = RequestMethod.POST)
    public String changeSave(@ModelAttribute("hist") MeterHistVO hist,
                             HttpServletRequest request,
                             Model model) {

        LoginUser loginUser = (LoginUser) request.getSession(true).getAttribute("loginUser");
        hist.setRegId(loginUser == null ? "unknown" : loginUser.getUserId());

        meterService.changeMeter(hist);
        return "redirect:/meter/change?meterNo=" + hist.getMeterNo();
    }
}
