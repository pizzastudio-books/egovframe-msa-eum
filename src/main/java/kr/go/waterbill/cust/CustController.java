package kr.go.waterbill.cust;

import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import kr.go.waterbill.sys.LoginUser;

@Controller
@RequestMapping("/cust")
public class CustController {

    private static final Logger log = LoggerFactory.getLogger(CustController.class);

    @Resource
    private CustService custService;

    @RequestMapping("/list")
    public String list(@ModelAttribute("search") CustSearchVO search, Model model) {
        model.addAttribute("list", custService.getCustList(search));
        model.addAttribute("areaList", custService.getAreaList());
        return "cust/list";
    }

    @RequestMapping("/form")
    public String form(@RequestParam(value = "custNo", required = false) String custNo,
                       HttpServletRequest request,
                       Model model) {

        CustVO cust = null;
        if (custNo != null && custNo.length() > 0) {
            cust = custService.getCust(custNo);
            model.addAttribute("readingList", custService.getRecentReading(custNo));
            addRecentCust(request.getSession(true), cust);
        }
        model.addAttribute("cust", cust);
        model.addAttribute("areaList", custService.getAreaList());
        model.addAttribute("useTypeList", custService.getUseTypeList());
        return "cust/form";
    }

    @RequestMapping(value = "/save", method = RequestMethod.POST)
    public String save(@ModelAttribute("cust") CustVO cust) {
        if (cust.getCustNo() == null || cust.getCustNo().length() == 0) {
            String custNo = custService.insertCust(cust);
            return "redirect:/cust/form?custNo=" + custNo;
        }
        custService.updateCust(cust);
        return "redirect:/cust/form?custNo=" + cust.getCustNo();
    }

    /** 2019년에 JPA 로 만들다 만 화면이 부르는 자리다. CustService.updateContact 주석을 볼 것 */
    @RequestMapping(value = "/saveContact", method = RequestMethod.POST)
    public String saveContact(@RequestParam("custNo") String custNo,
                              @RequestParam("telNo") String telNo,
                              @RequestParam("mobileNo") String mobileNo) {
        custService.updateContact(custNo, telNo, mobileNo);
        return "redirect:/cust/form?custNo=" + custNo;
    }

    @RequestMapping(value = "/close", method = RequestMethod.POST)
    public String close(@ModelAttribute("cust") CustVO cust) {
        custService.closeCust(cust);
        return "redirect:/cust/list";
    }

    /**
     * 수용가 목록 내려받기.
     *
     * 서버 로컬 디스크에 만든 파일을 다시 읽어 내려보낸다. 파드가 둘이면 파일을 만든 파드와
     * 읽는 파드가 달라질 수 있다. 10장에서 이 화면이 깨진다.
     */
    @RequestMapping("/download")
    public void download(@ModelAttribute("search") CustSearchVO search,
                         HttpServletRequest request,
                         HttpServletResponse response) {

        LoginUser loginUser = (LoginUser) request.getSession(true).getAttribute("loginUser");
        String userId = loginUser == null ? "anonymous" : loginUser.getUserId();

        String filePath = custService.makeCustCsv(search, userId);
        if (filePath == null) {
            return;
        }

        FileInputStream in = null;
        OutputStream out = null;
        try {
            File file = new File(filePath);
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition",
                    "attachment; filename=" + URLEncoder.encode(file.getName(), "UTF-8"));

            in = new FileInputStream(file);
            out = response.getOutputStream();
            byte[] buf = new byte[4096];
            int len = in.read(buf);
            while (len > 0) {
                out.write(buf, 0, len);
                len = in.read(buf);
            }
            out.flush();
        } catch (Exception e) {
            // 내려받기가 실패해도 화면에는 아무 말도 나가지 않는다. 20장에서 다룬다.
            log.error("수용가 목록 내려받기 실패 " + filePath, e);
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (Exception ignore) {
                    // 닫다가 나는 오류는 그냥 넘어간다
                }
            }
        }
    }

    /**
     * 최근에 본 수용가 다섯 개를 세션에 담는다.
     *
     * 톰캣 메모리 세션이라 프로세스가 죽으면 사라진다. 10장에서 파드가 2개가 되면
     * 방금 본 수용가가 목록에서 사라지는 일이 생긴다.
     */
    @SuppressWarnings("unchecked")
    private void addRecentCust(HttpSession session, CustVO cust) {
        if (cust == null) {
            return;
        }
        List<CustVO> recent = (List<CustVO>) session.getAttribute("recentCustList");
        if (recent == null) {
            recent = new ArrayList<CustVO>();
        }
        for (int i = 0; i < recent.size(); i++) {
            if (recent.get(i).getCustNo().equals(cust.getCustNo())) {
                recent.remove(i);
                break;
            }
        }
        recent.add(0, cust);
        while (recent.size() > 5) {
            recent.remove(recent.size() - 1);
        }
        session.setAttribute("recentCustList", recent);
    }
}
