package acheng1314.cn.util;

import lombok.extern.slf4j.Slf4j;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

@Slf4j
public class DateUtil {

    /**
     * 获取过去第几天的日期
     *
     * @param past
     * @return
     */
    public static String getPastDate(int past) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_YEAR, calendar.get(Calendar.DAY_OF_YEAR) - past);
        Date today = calendar.getTime();
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        return format.format(today);
    }

    /**
     * 获取未来 第几天的日期
     * @param past
     * @return
     */
    public static String getFutureDate(int past) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_YEAR, calendar.get(Calendar.DAY_OF_YEAR) + past);
        Date today = calendar.getTime();
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        return format.format(today);
    }

    /**
     * 自定义日期
     * 当天开始时间
     * @param date   自定义的日期
     * @return
     */
    public static LocalDateTime parseDateStartTime(LocalDate date) { return LocalDateTime.of(date, LocalTime.of(0, 0, 0)); }

    /**
     * 自定义日期
     * 当天结束时间
     * @param date   自定义的日期
     * @return
     */
    public static LocalDateTime parseDateEndTime(LocalDate date) { return LocalDateTime.of(date, LocalTime.of(23, 59, 59)); }
}
