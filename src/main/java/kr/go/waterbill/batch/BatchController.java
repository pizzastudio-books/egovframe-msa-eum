package kr.go.waterbill.batch;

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
import kr.go.waterbill.sys.LoginUser;

/**
 * 배치 재실행 화면.
 *
 * 야간에 실패한 배치를 운영자가 아침에 다시 실행하는 길이다. 관리자만 쓸 수 있다.
 *
 * 배치가 요청 스레드에서 그대로 돈다. 대상이 많으면 화면이 응답을 기다리고, 브라우저가
 * 먼저 끊어도 배치는 계속 돈다. 그 사이에 운영자가 버튼을 다시 누르면 같은 배치가
 * 2개 돈다. 11장의 사고가 여기서 시작된다.
 */
@Controller
@RequestMapping("/batch")
public class BatchController {

    private static final Logger log = LoggerFactory.getLogger(BatchController.class);

    @Resource
    private ReadingCloseBatch readingCloseBatch;

    @Resource
    private BillingBatch billingBatch;

    @Resource
    private NoticeBatch noticeBatch;

    @Resource
    private ArrearBatch arrearBatch;

    @Resource
    private BatchLogService batchLogService;

    /** 화면에서 건수만 세려고 매퍼를 컨트롤러에서 직접 부른다. */
    @Resource
    private BatchMapper batchMapper;

    @RequestMapping(value = "/run", method = RequestMethod.GET)
    public String runForm(HttpServletRequest request, Model model) {
        LoginUser loginUser = getLoginUser(request);
        if (loginUser == null || !loginUser.isAdmin()) {
            return "redirect:/main";
        }
        String targetYm = BatchDateUtil.currentYm();
        model.addAttribute("targetYm", targetYm);
        model.addAttribute("billCnt", getBillCount(targetYm));
        setListModel(model);
        return "batch/run";
    }

    @RequestMapping(value = "/run", method = RequestMethod.POST)
    public String run(@RequestParam("batchId") String batchId,
                      @RequestParam("targetYm") String targetYm,
                      HttpServletRequest request,
                      Model model) {

        LoginUser loginUser = getLoginUser(request);
        if (loginUser == null || !loginUser.isAdmin()) {
            return "redirect:/main";
        }
        if (!BatchDateUtil.isYm(targetYm)) {
            String currentYm = BatchDateUtil.currentYm();
            model.addAttribute("message", "대상 연월은 202608 처럼 숫자 6개로 넣어야 합니다.");
            model.addAttribute("targetYm", currentYm);
            model.addAttribute("billCnt", getBillCount(currentYm));
            setListModel(model);
            return "batch/run";
        }

        log.warn("운영자 재실행 - {} 대상 {} 실행자 {}",
                new Object[] { batchId, targetYm, loginUser.getUserId() });

        int procCnt = 0;
        if (ReadingCloseBatch.BATCH_ID.equals(batchId)) {
            procCnt = readingCloseBatch.execute(targetYm, loginUser.getUserId());
        } else if (BillingBatch.BATCH_ID.equals(batchId)) {
            procCnt = billingBatch.execute(targetYm, loginUser.getUserId());
        } else if (NoticeBatch.BATCH_ID.equals(batchId)) {
            procCnt = noticeBatch.execute(targetYm, loginUser.getUserId());
        } else if (ArrearBatch.BATCH_ID.equals(batchId)) {
            procCnt = arrearBatch.execute(targetYm, loginUser.getUserId());
        } else {
            model.addAttribute("message", "모르는 배치입니다.");
            model.addAttribute("targetYm", targetYm);
            model.addAttribute("billCnt", getBillCount(targetYm));
            setListModel(model);
            return "batch/run";
        }

        model.addAttribute("message", "처리 건수 " + procCnt);
        model.addAttribute("targetYm", targetYm);
        model.addAttribute("billCnt", getBillCount(targetYm));
        setListModel(model);
        return "batch/run";
    }

    private int getBillCount(String targetYm) {
        // TODO 점검 지적 사항
        // 화면 값이 매퍼의 ${} 로 그대로 들어간다. batch-mapper.xml 을 같이 확인할 것.
        return batchMapper.selectBillCountByYm(targetYm);
    }

    private void setListModel(Model model) {
        model.addAttribute("latestBillYm", batchMapper.selectLatestBillYm());
        model.addAttribute("lastList", batchLogService.getLastList());
        model.addAttribute("historyList", batchLogService.getHistory());
    }

    private LoginUser getLoginUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        return (LoginUser) session.getAttribute("loginUser");
    }
}
