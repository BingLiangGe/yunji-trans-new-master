package com.farsunset.lvxin.util;

import java.util.Calendar;
import java.util.Date;

/**
 * 获取表前缀
 */
public class TabSuffixUtils {

    /**
     * 获取好友列表后缀
     *
     * @return
     */
    public static String getTbSuffix() {
        int season = 0;
        Date date = new Date();
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        int month = c.get(Calendar.MONTH);
        switch (month) {
            case Calendar.JANUARY:
            case Calendar.FEBRUARY:
            case Calendar.MARCH:
                season = 1;
                break;
            case Calendar.APRIL:
            case Calendar.MAY:
            case Calendar.JUNE:
                season = 2;
                break;
            case Calendar.JULY:
            case Calendar.AUGUST:
            case Calendar.SEPTEMBER:
                season = 3;
                break;
            case Calendar.OCTOBER:
            case Calendar.NOVEMBER:
            case Calendar.DECEMBER:
                season = 4;
                break;
            default:
                break;
        }
        int year = c.get(Calendar.YEAR);
        return "_" + year + "_" + season;
    }
}
