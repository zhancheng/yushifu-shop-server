package com.jemmy.framework.utils;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

public class DateUtils {

    public static Boolean isExpired(String dateStr) {
        try {
            boolean isDate = Pattern.matches("^\\d*-\\d*-\\d*$", dateStr);
            String dateEnd = isDate ? dateStr : dateStr.replace("T", " ");
            DateFormat df = new SimpleDateFormat(isDate ? "yyyy-MM-dd" : "yyyy-MM-dd HH:mm");
            Date dt = df.parse(dateEnd);
            if ((dt.getTime() + (isDate ? (1000 * 60 * 60 * 24) : 0)) < new Date().getTime()) {
                return true;
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return false;
    }

    public static Boolean isExpired(Date date) {
        if (date == null) {
            return true;
        }

        return date.getTime() < new Date().getTime();
    }

    /**
     * 判断延时过期
     *
     * @param date 日期
     * @param delay   延时毫秒数
     * @return 是否过期
     */
    public static Boolean isDelayExpired(Date date, Long delay) {
        return (date.getTime() + delay) < new Date().getTime();
    }

    public static Date getDate(String pattern) {
        DateFormat df = new SimpleDateFormat(pattern);
        try {
            return df.parse(df.format(new Date()));
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }

    public static Date parse(String dateStr) {
        try {
            dateStr = dateStr.replaceAll("-", "/");
            boolean isDate = Pattern.matches("^\\d*/\\d*/\\d*$", dateStr);
            String dateEnd = isDate ? dateStr : dateStr.replace("T", " ");
            DateFormat df = new SimpleDateFormat(isDate ? "yyyy/MM/dd" : "yyyy/MM/dd HH:mm");
            return df.parse(dateEnd);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static String formatNow() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
    }

    public static Date add(Date date, int field, int amount) {
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.add(field, amount);
        return c.getTime();
    }

    /**
     * 获取两个时间段重合的时间段
     */
    public static List<Date> getCoincidencePeriod(Date ss, Date se, Date es, Date ee) {
        if (se.before(es) || ss.after(ee)) {
            return new ArrayList<>();
        }

        List<Date> res = new ArrayList<>();

        res.add(new Date(Math.max(ss.getTime(), es.getTime())));
        res.add(new Date(Math.min(se.getTime(), ee.getTime())));

        return res;
    }

    public static String format(Date date) {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(date);
    }

    /**
     * 获取剩余天数
     */
    public static Integer getRemainingDay(Date date) {
        if (date == null) {
            return null;
        }

        Date now = new Date();

        if (now.after(date)) {
            return null;
        }

        return (int) ((date.getTime() - now.getTime()) / (1000 * 60 * 60 * 24));
    }

    /**
     * 判断时间范围内
     */
    public static boolean scope(Date start, Date end) {
        Date date = new Date();
        return date.after(start) && date.before(end);
    }
}
