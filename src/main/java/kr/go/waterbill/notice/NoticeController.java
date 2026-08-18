package kr.go.waterbill.notice;

import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import kr.go.waterbill.common.CodeService;
import kr.go.waterbill.common.Paging;

@Controller
@RequestMapping("/notice")
public class NoticeController {

    private static final Logger log = LoggerFactory.getLogger(NoticeController.class);

    @Resource
    private NoticeService noticeService;

    @Resource
    private CodeService codeService;

    /** 고지서 목록. */
    @RequestMapping("/list")
    public String list(NoticeVO cond, Paging paging, Model model) {

        if (cond.getBillYm() == null || cond.getBillYm().length() == 0) {
            cond.setBillYm(lastMonth());
        }
        /*
         * 정렬 칸을 화면에서 받은 그대로 매퍼에 넘긴다.
         * TODO 점검 지적 사항 — 넘어온 값을 확인하지 않는다. notice-mapper.xml 의
         * selectList 에서 ${cond.sortColumn} 으로 들어간다.
         */
        List<NoticeVO> noticeList = noticeService.getNoticeList(cond, paging);

        model.addAttribute("cond", cond);
        model.addAttribute("paging", paging);
        model.addAttribute("noticeList", noticeList);
        model.addAttribute("sendStatList", codeService.getCodeList("SENDSTAT"));
        return "notice/list";
    }

    /** 발송 화면. */
    @RequestMapping("/send")
    public String sendForm(@RequestParam(value = "billYm", required = false) String billYm,
                           Model model) {

        String targetYm = (billYm == null || billYm.length() == 0) ? lastMonth() : billYm;
        List<NoticeVO> targetList = noticeService.getTargetList(targetYm);

        model.addAttribute("billYm", targetYm);
        model.addAttribute("targetList", targetList);
        model.addAttribute("targetCnt", Integer.valueOf(targetList.size()));
        model.addAttribute("sendTypeList", codeService.getCodeList("SENDTYPE"));
        model.addAttribute("progress", noticeService.getProgress(targetYm));
        return "notice/send";
    }

    /** 고지서 한 건 만들기. */
    @RequestMapping(value = "/make", method = RequestMethod.POST)
    public String make(@RequestParam("billYm") String billYm,
                       @RequestParam("custNo") String custNo,
                       Model model) {
        try {
            noticeService.makeNotice(billYm, custNo);
        } catch (Exception e) {
            log.error("고지서를 만들지 못했습니다. " + billYm + " " + custNo, e);
            model.addAttribute("message", "고지서를 만들지 못했습니다. " + e.getMessage());
        }
        return "redirect:/notice/list?billYm=" + billYm;
    }

    /** 고지서 일괄 만들기. 화면에서 누르면 그 자리에서 다 돌 때까지 기다린다. */
    @RequestMapping(value = "/makeAll", method = RequestMethod.POST)
    public String makeAll(@RequestParam("billYm") String billYm) {
        noticeService.makeNoticeAll(billYm);
        return "redirect:/notice/send?billYm=" + billYm;
    }

    /** 문자 일괄 발송. */
    @RequestMapping(value = "/sendAll", method = RequestMethod.POST)
    public String sendAll(@RequestParam("billYm") String billYm) {
        noticeService.sendAll(billYm);
        return "redirect:/notice/send?billYm=" + billYm;
    }

    /** 진행 상황. 화면이 주기마다 물어본다. */
    @RequestMapping("/progress")
    public @ResponseBody String progress(@RequestParam("key") String key) {
        return noticeService.getProgress(key);
    }

    /**
     * 고지서 PDF 내려받기.
     *
     * 파일은 서버 로컬 디스크에 있다. 파드가 둘이면 고지서를 만든 쪽에만 파일이 있어
     * 다른 쪽으로 들어온 내려받기는 파일을 못 찾는다. 10장에서 다룬다.
     */
    @RequestMapping("/download")
    public void download(@RequestParam("billYm") String billYm,
                         @RequestParam("custNo") String custNo,
                         HttpServletResponse response) {

        NoticeVO notice = noticeService.getNotice(billYm, custNo);
        if (notice == null || notice.getPdfPath() == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        FileInputStream in = null;
        try {
            File file = new File(notice.getPdfPath());
            String fileName = URLEncoder.encode(
                    billYm + "_" + custNo + "_수도요금고지서.pdf", "UTF-8");

            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition",
                    "attachment; filename=\"" + fileName + "\"");
            response.setContentLength((int) file.length());

            in = new FileInputStream(file);
            OutputStream out = response.getOutputStream();
            IOUtils.copy(in, out);
            out.flush();

        } catch (Exception e) {
            // 지저분한 부분 — 예외를 삼키고 로그만 남긴다. 화면에는 빈 파일이 내려간다.
            log.error("고지서 파일을 내려주지 못했습니다. " + notice.getPdfPath(), e);
        } finally {
            IOUtils.closeQuietly(in);
        }
    }

    private String lastMonth() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, -1);
        return new SimpleDateFormat("yyyyMM").format(cal.getTime());
    }
}
