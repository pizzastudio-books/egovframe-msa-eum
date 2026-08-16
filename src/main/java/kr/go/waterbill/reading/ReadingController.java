package kr.go.waterbill.reading;

import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import kr.go.waterbill.common.CodeService;
import kr.go.waterbill.sys.LoginUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.propertyeditors.CustomDateEditor;
import org.springframework.beans.propertyeditors.CustomNumberEditor;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 검침 화면.
 *
 * 계획 조회 → 검침 입력 → 마감 순서로 쓴다. 검침원 계정은 자기 구역만 보인다.
 */
@Controller
@RequestMapping("/reading")
public class ReadingController {

    private static final Logger log = LoggerFactory.getLogger(ReadingController.class);

    /** 검침 구분 코드 그룹 (10 정상 · 20 추정 · 30 불능) */
    private static final String GRP_READ_TYPE = "READTYPE";

    @Resource
    private ReadingService readingService;

    @Resource
    private ReadingPhotoService readingPhotoService;

    @Resource
    private CodeService codeService;

    /**
     * 화면에서 온 문자열을 날짜와 숫자로 바꾼다.
     *
     * 검침일은 yyyy-MM-dd 로만 받는다. 빈 칸은 null 로 넘긴다.
     */
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        format.setLenient(false);
        binder.registerCustomEditor(Date.class, new CustomDateEditor(format, true));
        binder.registerCustomEditor(BigDecimal.class,
                new CustomNumberEditor(BigDecimal.class, true));
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    /** 검침 계획 조회. 구역마다 대상 수·처리 수·마감 여부가 나온다. */
    @RequestMapping("/plan")
    public String plan(@RequestParam(value = "planYm", required = false) String planYm,
                       HttpSession session, Model model) {

        if (planYm == null || planYm.length() == 0) {
            planYm = readingService.getDefaultYm(thisYm());
        }
        LoginUser loginUser = (LoginUser) session.getAttribute("loginUser");
        String areaCd = limitArea(loginUser, null);

        List<ReadingPlanVO> planList = readingService.getPlanList(planYm, areaCd);
        model.addAttribute("planYm", planYm);
        model.addAttribute("planList", planList);
        return "reading/plan";
    }

    /** 검침 마감. 대상이 다 안 들어왔으면 되돌려 보낸다. */
    @RequestMapping(value = "/close", method = RequestMethod.POST)
    public String close(@RequestParam("planYm") String planYm,
                        @RequestParam("areaCd") String areaCd,
                        HttpSession session, RedirectAttributes redirect) {

        LoginUser loginUser = (LoginUser) session.getAttribute("loginUser");
        try {
            readingService.closeReading(planYm, areaCd, loginUser.getUserId());
            redirect.addFlashAttribute("message", areaCd + " 구역을 마감했습니다.");
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("message", e.getMessage());
        }
        redirect.addAttribute("planYm", planYm);
        return "redirect:/reading/plan";
    }

    /** 검침 목록. 검침이 안 들어온 수용가도 함께 나온다. */
    @RequestMapping("/list")
    public String list(ReadingSearchVO search, HttpSession session, Model model) {

        if (search.getReadYm() == null || search.getReadYm().length() == 0) {
            search.setReadYm(readingService.getDefaultYm(thisYm()));
        }
        LoginUser loginUser = (LoginUser) session.getAttribute("loginUser");
        search.setAreaCd(limitArea(loginUser, search.getAreaCd()));

        if (search.getSortColumn() == null || search.getSortColumn().length() == 0) {
            search.setSortColumn("c.cust_no");
        }

        List<ReadingVO> readingList = readingService.getReadingList(search);
        model.addAttribute("search", search);
        model.addAttribute("readingList", readingList);
        model.addAttribute("readTypeList", codeService.getCodeList(GRP_READ_TYPE));
        // 프로세스 안 맵에 담아 둔 진행 상황이다. 다른 파드에서 입력한 것은 여기에 안 보인다
        model.addAttribute("progress",
                readingService.getProgress(search.getReadYm(), search.getAreaCd()));
        return "reading/list";
    }

    /** 검침 입력 화면. 지난 지침과 이미 올린 사진을 함께 보여 준다. */
    @RequestMapping("/form")
    public String form(@RequestParam("readYm") String readYm,
                       @RequestParam("custNo") String custNo,
                       Model model) {

        ReadingVO reading = readingService.getReading(readYm, custNo);
        model.addAttribute("reading", reading);
        model.addAttribute("photoList", readingPhotoService.getPhotoList(readYm, custNo));
        model.addAttribute("readTypeList", codeService.getCodeList(GRP_READ_TYPE));
        return "reading/form";
    }

    /**
     * 검침 저장.
     *
     * 검침과 사진을 함께 받는다. 사진 저장에 실패해도 검침은 남는다.
     */
    @RequestMapping(value = "/save", method = RequestMethod.POST)
    public String save(ReadingVO reading,
                       @RequestParam(value = "photo", required = false) MultipartFile[] photos,
                       HttpSession session, RedirectAttributes redirect) {

        LoginUser loginUser = (LoginUser) session.getAttribute("loginUser");
        try {
            readingService.saveReading(reading, loginUser.getUserId());
            readingPhotoService.savePhotos(reading.getReadYm(), reading.getCustNo(), photos);
            redirect.addFlashAttribute("message", "저장했습니다.");
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("message", e.getMessage());
        }
        redirect.addAttribute("readYm", reading.getReadYm());
        redirect.addAttribute("areaCd", reading.getAreaCd());
        return "redirect:/reading/list";
    }

    /**
     * 검침 사진 내려주기.
     *
     * 서버 로컬 디스크에서 바로 읽는다. 파일이 없으면 404 를 낸다. 컨테이너를 다시 만들거나
     * 파드가 둘이 되면 여기에서 404 가 난다. 3장과 10장에서 다룬다.
     */
    @RequestMapping("/photo")
    public void photo(@RequestParam("photoSeq") long photoSeq, HttpServletResponse response) {

        ReadingPhotoVO photo = readingPhotoService.getPhoto(photoSeq);
        if (photo == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        File file = new File(photo.getFilePath());
        if (!file.exists()) {
            log.warn("검침 사진이 디스크에 없다: {}", photo.getFilePath());
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        FileInputStream input = null;
        try {
            response.setContentType("image/jpeg");
            response.setContentLength((int) file.length());
            input = new FileInputStream(file);
            OutputStream output = response.getOutputStream();
            byte[] buffer = new byte[8192];
            int length = input.read(buffer);
            while (length > 0) {
                output.write(buffer, 0, length);
                length = input.read(buffer);
            }
            output.flush();
        } catch (Exception e) {
            // 예외를 삼킨다. 화면에는 깨진 이미지만 나온다
            log.error("검침 사진 내려주기 실패: " + photo.getFilePath(), e);
        } finally {
            if (input != null) {
                try {
                    input.close();
                } catch (Exception ignore) {
                    log.debug("사진 파일 닫기 실패", ignore);
                }
            }
        }
    }

    /** 검침원 계정은 자기 구역만 본다. 관리자와 부과담당은 전부 본다. */
    private String limitArea(LoginUser loginUser, String areaCd) {
        if (loginUser == null || loginUser.isAdmin()) {
            return areaCd;
        }
        if (loginUser.getAreaCd() != null && loginUser.getAreaCd().length() > 0) {
            return loginUser.getAreaCd();
        }
        return areaCd;
    }

    private String thisYm() {
        return new SimpleDateFormat("yyyyMM").format(new Date());
    }
}
