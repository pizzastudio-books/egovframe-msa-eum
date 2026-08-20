package kr.go.waterbill.batch;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * 배치가 쓰는 연월 계산.
 *
 * JDK 8로 버전 업그레이드하기 전에 만든 코드라 Calendar를 그대로 쓴다.
 */
public class BatchDateUtil {

    private static final String YM_FORMAT = "yyyyMM";

    private BatchDateUtil() {
    }

    /** 오늘이 속한 연월. 예: 202608 */
    public static String currentYm() {
        return new SimpleDateFormat(YM_FORMAT).format(new Date());
    }

    /** 연월에 개월 수를 더하거나 뺀다. addMonth("202601", -1) 이면 202512 다. */
    public static String addMonth(String ym, int month) {
        Calendar cal = toCalendar(ym);
        cal.add(Calendar.MONTH, month);
        return new SimpleDateFormat(YM_FORMAT).format(cal.getTime());
    }

    /** 화면에서 넘어온 연월이 202608처럼 6글자인지 확인한다. */
    public static boolean isYm(String ym) {
        if (ym == null || ym.length() != 6) {
            return false;
        }
        for (int i = 0; i < ym.length(); i++) {
            if (!Character.isDigit(ym.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private static Calendar toCalendar(String ym) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.YEAR, Integer.parseInt(ym.substring(0, 4)));
        cal.set(Calendar.MONTH, Integer.parseInt(ym.substring(4, 6)) - 1);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal;
    }
}
