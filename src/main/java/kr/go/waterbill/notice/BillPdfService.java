package kr.go.waterbill.notice;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

/**
 * 고지서 PDF 만들기.
 *
 * 서버에 있어야 하는 파일이 두 개다.
 *   1. 한글 폰트 파일 (report.font.path). 없으면 한글이 네모로 나온다.
 *   2. 보고서 라이선스 파일 (report.license.path). 없으면 예외가 난다.
 *
 * 둘 다 2013년에 서버에 손으로 넣은 것이라 형상관리에 들어 있지 않다.
 * 컨테이너 이미지를 만들면 두 파일이 빠진다. 4장에서 다룬다.
 */
@Service
public class BillPdfService {

    private static final Logger log = LoggerFactory.getLogger(BillPdfService.class);

    /*
     * 첨부 경로가 코드에 그대로 들어 있다. application.properties 의 attach.dir 과
     * 같은 값인데 이쪽은 2015년에 급하게 넣으면서 문자열로 적었다.
     * 서버 로컬 디스크라 파드를 늘리면 만든 쪽에서만 파일이 보인다. 10장에서 걸린다.
     */
    private static final String ATTACH_ROOT = "/data/attach";

    private static final DecimalFormat AMT_FORMAT = new DecimalFormat("#,##0");
    private static final String YMD = "yyyy-MM-dd";

    @Value("${report.font.path}")
    private String fontPath;

    @Value("${report.license.path}")
    private String licensePath;

    /**
     * 고지서 한 건을 만들고 파일 경로를 돌려준다.
     * 경로는 /data/attach/bill/{부과연월}/{수용가번호}.pdf 이다.
     */
    public String makePdf(NoticeVO notice, List<NoticeItemVO> itemList) {

        checkLicense();

        String dirPath = ATTACH_ROOT + "/bill/" + notice.getBillYm();
        File dir = new File(dirPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String pdfPath = dirPath + "/" + notice.getCustNo() + ".pdf";

        Document document = new Document(PageSize.A4, 40, 40, 50, 40);
        OutputStream out = null;
        try {
            out = new FileOutputStream(pdfPath);
            PdfWriter.getInstance(document, out);
            document.open();

            BaseFont baseFont = loadFont();
            Font titleFont = new Font(baseFont, 18);
            Font headFont = new Font(baseFont, 11);
            Font bodyFont = new Font(baseFont, 10);

            Paragraph title = new Paragraph("상수도 요금 고지서", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20f);
            document.add(title);

            document.add(new Paragraph("부과 연월 : " + notice.getBillYm(), headFont));
            document.add(new Paragraph("수용가 번호 : " + notice.getCustNo(), headFont));
            document.add(new Paragraph("성명 : " + nvl(notice.getCustNm()), headFont));
            document.add(new Paragraph("주소 : " + nvl(notice.getAddr()) + " "
                    + nvl(notice.getAddrDetail()), headFont));
            document.add(new Paragraph("사용량 : " + nvl(notice.getUseTon()) + " 톤", headFont));
            document.add(new Paragraph("납부 마감일 : " + formatDate(notice.getDueDt()), headFont));
            document.add(new Paragraph(" ", bodyFont));

            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100f);
            table.addCell(headCell("항목", headFont));
            table.addCell(headCell("금액 (원)", headFont));
            if (itemList != null) {
                for (int i = 0; i < itemList.size(); i++) {
                    NoticeItemVO item = itemList.get(i);
                    table.addCell(bodyCell(nvl(item.getItemNm()), bodyFont, Element.ALIGN_LEFT));
                    table.addCell(bodyCell(formatAmt(item.getAmt()), bodyFont, Element.ALIGN_RIGHT));
                }
            }
            table.addCell(bodyCell("합계", headFont, Element.ALIGN_LEFT));
            table.addCell(bodyCell(formatAmt(notice.getTotalAmt()), headFont, Element.ALIGN_RIGHT));
            document.add(table);

            Paragraph foot = new Paragraph(
                    "\n이 고지서는 전자서명이 들어간 문서입니다. 문의 : 상수도사업소 요금부과팀",
                    bodyFont);
            foot.setSpacingBefore(20f);
            document.add(foot);

            document.close();
            log.info("고지서를 만들었습니다. {} {} {}",
                    notice.getBillYm(), notice.getCustNo(), pdfPath);

        } catch (IOException e) {
            throw new IllegalStateException("고지서 PDF 를 만들지 못했습니다. 수용가 "
                    + notice.getCustNo(), e);
        } catch (Exception e) {
            throw new IllegalStateException("고지서 PDF 를 만들지 못했습니다. 수용가 "
                    + notice.getCustNo(), e);
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (IOException e) {
                    // 지저분한 부분 — 닫다가 난 예외는 그냥 넘긴다.
                    log.warn("PDF 파일을 닫지 못했습니다. {}", pdfPath);
                }
            }
        }
        return pdfPath;
    }

    /**
     * 한글 폰트를 읽는다.
     *
     * 폰트 파일이 없으면 기본 폰트로 넘어간다. 그러면 PDF 는 만들어지지만 한글이
     * 전부 네모로 나온다. 2020년 8월에 실제로 이렇게 나갔다.
     */
    private BaseFont loadFont() {
        try {
            return BaseFont.createFont(fontPath, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
        } catch (Exception e) {
            // 지저분한 부분 — 예외를 삼키고 로그만 남긴다.
            log.error("한글 폰트 파일을 읽지 못했습니다. 경로 " + fontPath, e);
            try {
                return BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI,
                        BaseFont.NOT_EMBEDDED);
            } catch (Exception ex) {
                throw new IllegalStateException("고지서 폰트를 읽지 못했습니다.", ex);
            }
        }
    }

    /** 라이선스 파일이 없으면 예외를 낸다. 이건 삼키지 않는다. */
    private void checkLicense() {
        File license = new File(licensePath);
        if (!license.exists()) {
            throw new IllegalStateException(
                    "고지서 라이선스 파일이 없습니다. 경로 " + licensePath);
        }
    }

    private PdfPCell headCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(6f);
        return cell;
    }

    private PdfPCell bodyCell(String text, Font font, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(align);
        cell.setPadding(6f);
        return cell;
    }

    private String formatAmt(BigDecimal amt) {
        if (amt == null) {
            return "0";
        }
        return AMT_FORMAT.format(amt);
    }

    private String formatDate(java.util.Date date) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat(YMD).format(date);
    }

    private String nvl(Object value) {
        if (value == null) {
            return "";
        }
        return String.valueOf(value);
    }
}
