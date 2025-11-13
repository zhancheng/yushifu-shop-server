package com.jemmy.framework.utils;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class TimeUtil {

    public static final String PATTERN_1 = "yyyy-MM-dd";
    public static final String PATTERN_2 = "yyyy-MM-dd HH:mm:ss";
    public static final String PATTERN_3 = "yy-MM-dd";
    public static final String PATTERN_4 = "yy-MM-dd HH:mm:ss";
    public static final String PATTERN_5 = "yy年MM月dd日";
    public static final String PATTERN_6 = "yyyyMM";
    public static final String PATTERN_7 = "MM月dd日";


    public static String getNowTime() {
        return getNowTime(PATTERN_1);
    }

    public static String getNowTime(String dateFormat) {
        SimpleDateFormat sdf = new SimpleDateFormat(dateFormat, Locale.CHINESE);
        return sdf.format(new Date());
    }

    public static Date getDayBefore(Date oldDate, int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(oldDate);
        calendar.add(Calendar.DATE, -days);
        return calendar.getTime();
    }

    public static Date getDayAfter(Date oldDate, int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(oldDate);
        calendar.add(Calendar.DATE, days);
        return calendar.getTime();
    }

    public static Date getDayBeforeByMonth(Date oldDate, int months) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(oldDate);
        calendar.add(Calendar.MONTH, -months);
        return calendar.getTime();
    }

    public static Date getFirstDayOfCurrMonth() {
        return getFirstDayOfMonth(new Date());
    }

    public static Date getFirstDayOfMonth(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.DATE, 1);
        return formatDate(calendar.getTime(), PATTERN_1);
    }

    public static Date getLastDayOfCurrMonth() {
        return getLastDayOfMonth(new Date());
    }

    public static Date getLastDayOfMonth(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.DATE, calendar.getActualMaximum(Calendar.DATE));
        return formatDate(calendar.getTime(), PATTERN_1);
    }

    public static int daysBetween(Date startDate, Date endDate) {
        Date formatedStartDate = formatDate(startDate, PATTERN_1);
        Date formatedEndDate = formatDate(endDate, PATTERN_1);
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(formatedStartDate);
        long startTime = calendar.getTimeInMillis();
        calendar.setTime(formatedEndDate);
        long endTime = calendar.getTimeInMillis();
        long days = (endTime - startTime) / 86400000L;
        return Long.valueOf(days).intValue();
    }

    public static Date getDate(Date date) {
        return format(format(date, PATTERN_1), PATTERN_1);
    }

    public static String format(Date date, String format) {
        if (ClassUtils.isExist(format)) {
            SimpleDateFormat dateFormat = new SimpleDateFormat(format);
            return dateFormat.format(date);
        } else {
            return null;
        }
    }

    public static Date format(String dateStr, String format) {
        if (ClassUtils.isExist(dateStr) && ClassUtils.isExist(format)) {
            SimpleDateFormat formatter = new SimpleDateFormat(format);
            ParsePosition pos = new ParsePosition(0);
            return formatter.parse(dateStr, pos);
        } else {
            return null;
        }
    }

    public static Date formatDate(Date date, String format) {
        return format(format(date, format), format);
    }

    public static int getCurrentYear() {
        Calendar cal = Calendar.getInstance();
        return cal.get(Calendar.YEAR);
    }

    public static String getCurrentSimpleYear() {
        SimpleDateFormat formatter = new SimpleDateFormat("yy", Locale.CHINESE);
        return formatter.format(Calendar.getInstance().getTime());
    }

    public static int getCurrentMonth() {
        Calendar cal = Calendar.getInstance();
        return cal.get(Calendar.MONTH) + 1;
    }

    public static String getCurrentFullMonth() {
        SimpleDateFormat formatter = new SimpleDateFormat("MM", Locale.CHINESE);
        return formatter.format(Calendar.getInstance().getTime());
    }

    public static int getCurrentDay() {
        Calendar cal = Calendar.getInstance();
        return cal.get(Calendar.DATE);
    }

    public static String getCurrentFullDay() {
        SimpleDateFormat formatter = new SimpleDateFormat("dd", Locale.CHINESE);
        return formatter.format(Calendar.getInstance().getTime());
    }

    public static int getAge(Date birthday) {
        LocalDate birthLocalDate = LocalDate.ofInstant(birthday.toInstant(), Calendar.getInstance().getTimeZone().toZoneId());
        LocalDate now = LocalDate.now();
        return birthLocalDate.until(now).getYears();
    }

    public static int getWeekDay() {
        Calendar now = Calendar.getInstance();
        boolean isFirstSunday = now.getFirstDayOfWeek() == Calendar.SUNDAY;
        int weekDay = now.get(Calendar.DAY_OF_WEEK);
        if (isFirstSunday) {
            --weekDay;
            if (weekDay == 0) {
                weekDay = 7;
            }
        }

        return weekDay;
    }

    public static List<String> getFullDateByMonth(String yearOfMonth) {
        List<String> list = new ArrayList<>();
        SimpleDateFormat formatter = new SimpleDateFormat(PATTERN_1);
        int year = Integer.parseInt(yearOfMonth.substring(0, 4));
        int month = Integer.parseInt(yearOfMonth.substring(5));
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.YEAR, year);
        cal.set(Calendar.MONTH, month - 1);
        cal.set(Calendar.DATE, 1);
        cal.set(Calendar.DATE, cal.getActualMaximum(Calendar.DATE));
        Date lastDate = cal.getTime();
        Calendar last = Calendar.getInstance();
        last.setTime(lastDate);
        cal.set(Calendar.DATE, 1);
        list.add(formatter.format(cal.getTime()));

        while (cal.getTime().before(lastDate)) {
            cal.add(Calendar.DAY_OF_YEAR, 1);
            list.add(formatter.format(cal.getTime()));
        }

        return list;
    }

    public static String getFirstDayOfNextMonth(String dateStr, String dateFormat) {
        Date start = null;
        if (dateStr != null && !dateStr.trim().isEmpty()) {
            start = format(dateStr, dateFormat);
        } else {
            start = format(getNowTime(), PATTERN_1);
        }

        Calendar c = Calendar.getInstance();
        c.setTime(start);
        c.set(Calendar.DATE, 1);
        c.add(Calendar.MONTH, 1);
        return format(c.getTime(), dateFormat);
    }

    public static String getFirstDayOfThisMonth(String dateStr, String dateFormat) {
        Date start = null;
        if (dateStr != null && !dateStr.trim().isEmpty()) {
            start = format(dateStr, dateFormat);
        } else {
            start = format(getNowTime(), PATTERN_1);
        }

        Calendar c = Calendar.getInstance();
        c.setTime(start);
        c.set(Calendar.DATE, 1);
        return format(c.getTime(), dateFormat);
    }

    public static int getDayOfWeek(String dateStr) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(format(dateStr, PATTERN_1));
        return calendar.get(Calendar.DAY_OF_WEEK);
    }

    public static String addMonth(String dateStr, String dateFormat, int count) {
        LocalDate startDate = LocalDate.parse(dateStr, DateTimeFormatter.ofPattern(dateFormat));
        LocalDate result = startDate.plusMonths(count);
        return result.format(DateTimeFormatter.ofPattern(dateFormat));
    }

    public static Date getNextYear(Date startDate) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(startDate);

        // 将时、分、秒和毫秒设置为最大值
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);

        calendar.add(Calendar.YEAR, 1);
//        calendar.add(Calendar.DATE, -1);
        return formatDate(calendar.getTime(), PATTERN_2);
    }

}
