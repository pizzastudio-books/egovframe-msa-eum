package kr.go.waterbill.sys;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    @Resource
    private LoginService loginService;

    @RequestMapping(value = "/login", method = RequestMethod.GET)
    public String loginForm() {
        return "sys/login";
    }

    @RequestMapping(value = "/login", method = RequestMethod.POST)
    public String login(@RequestParam("userId") String userId,
                        @RequestParam("passwd") String passwd,
                        HttpServletRequest request,
                        Model model) {

        LoginUser loginUser = loginService.login(userId, passwd);
        if (loginUser == null) {
            model.addAttribute("message", "아이디 또는 비밀번호가 맞지 않습니다.");
            return "sys/login";
        }
        request.getSession(true).setAttribute("loginUser", loginUser);
        return "redirect:/main";
    }

    @RequestMapping("/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/login";
    }

    @RequestMapping("/main")
    public String main() {
        return "sys/main";
    }

    /** 배포 확인용. 데이터베이스는 안 본다. 6장에서 이 점이 문제가 된다. */
    @RequestMapping("/health")
    public @org.springframework.web.bind.annotation.ResponseBody String health() {
        return "OK";
    }
}
