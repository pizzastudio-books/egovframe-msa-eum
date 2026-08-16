package kr.go.waterbill.payment;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 화면 서식.
 *
 * 화면이 JSP 이고 JSTL core 만 쓰기 때문에 날짜와 금액을 자바에서 문자열로 만든다.
 * 2013년에 수납 화면부터 이렇게 했고 다른 업무도 따라 했다.
 */
public final class DisplayUtil {

    private DisplayUtil() {
    }

    public static String date(Date value) {
        if (value == null) {
            return "";
        }
        return new SimpleDateFormat("yyyy-MM-dd").format(value);
    }

    public static String dateTime(Date value) {
        if (value == null) {
            return "";
        }
        return new SimpleDateFormat("yyyy-MM-dd HH:mm").format(value);
    }

    public static String amount(BigDecimal value) {
        if (value == null) {
            return "0";
        }
        return new DecimalFormat("#,##0").format(value);
    }
}
