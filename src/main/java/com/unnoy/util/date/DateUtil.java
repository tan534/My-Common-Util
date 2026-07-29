package com.unnoy.util.date;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 日期时间工具类，提供日期字符串与Date对象的互转（自动识别格式）、日期加减、字段获取、间隔计算、边界值获取等操作。
 *
 * <p>适用场景：
 * <ul>
 *   <li>REST接口入参的日期字符串解析（自动识别格式，无需指定pattern）</li>
 *   <li>日期字段的计算与比较（加减天数、计算间隔）</li>
 *   <li>报表统计中的日期边界（月初/月末/年初）</li>
 * </ul>
 *
 * <p>设计原则：
 * <ul>
 *   <li>线程安全：使用 ThreadLocal&lt;SimpleDateFormat&gt; 避免并发问题</li>
 *   <li>自动识别格式：遍历 {@link DateStyle} 枚举，精确匹配后选出最优格式</li>
 *   <li>转换方法失败返回 null，字段获取失败返回 0</li>
 * </ul>
 */
public final class DateUtil {

    private DateUtil() {
    }

    private static final ThreadLocal<SimpleDateFormat> THREAD_LOCAL = new ThreadLocal<SimpleDateFormat>();

    /**
     * 获取当前线程的 SimpleDateFormat，使用双重检查加锁确保线程安全。
     */
    private static SimpleDateFormat getDateFormat(String pattern) {
        SimpleDateFormat sdf = THREAD_LOCAL.get();
        if (sdf == null) {
            synchronized (DateUtil.class) {
                sdf = THREAD_LOCAL.get();
                if (sdf == null) {
                    sdf = new SimpleDateFormat();
                    sdf.setLenient(false);
                    THREAD_LOCAL.set(sdf);
                }
            }
        }
        sdf.applyPattern(pattern);
        return sdf;
    }

    // ==================== 解析：字符串 → Date ====================

    /**
     * 自动识别日期字符串格式并解析为 Date。
     *
     * <p>应用场景：前端传入的日期字符串格式不确定时，无需手动指定格式。
     * 按 {@link DateStyle} 枚举顺序从高精度到低精度尝试匹配，选择最匹配的格式。
     *
     * @param dateStr 日期字符串，如 "2026-07-27"、"20260727"、"2026-07-27 14:30:00"
     * @return 解析结果，失败返回 null
     */
    public static Date parse(String dateStr) {
        if (dateStr == null) {
            return null;
        }
        DateStyle style = getDateStyle(dateStr);
        return style != null ? parse(dateStr, style) : null;
    }

    /**
     * 按指定枚举格式解析日期字符串。
     */
    public static Date parse(String dateStr, DateStyle style) {
        if (dateStr == null || style == null) {
            return null;
        }
        return parse(dateStr, style.getValue());
    }

    /**
     * 按指定格式解析日期字符串。
     *
     * @param dateStr 日期字符串
     * @param pattern 日期格式，如 "yyyy-MM-dd"
     * @return 解析结果，失败返回 null
     */
    public static Date parse(String dateStr, String pattern) {
        if (dateStr == null || pattern == null) {
            return null;
        }
        try {
            ParsePosition pos = new ParsePosition(0);
            Date result = getDateFormat(pattern).parse(dateStr, pos);
            if (pos.getIndex() != dateStr.length()) {
                return null;
            }
            return result;
        } catch (Exception e) {
            return null;
        }
    }

    // ==================== 格式化：Date → 字符串 ====================

    /**
     * 按枚举格式将 Date 格式化为字符串。
     */
    public static String format(Date date, DateStyle style) {
        if (date == null || style == null) {
            return null;
        }
        return format(date, style.getValue());
    }

    /**
     * 按指定格式将 Date 格式化为字符串。
     *
     * @param date   日期对象
     * @param pattern 格式字符串，如 "yyyy-MM-dd HH:mm:ss"
     * @return 格式化结果，失败返回 null
     */
    public static String format(Date date, String pattern) {
        if (date == null || pattern == null) {
            return null;
        }
        try {
            return getDateFormat(pattern).format(date);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 获取当前时间的格式化字符串。
     *
     * @param style 日期格式
     * @return 格式化后的时间字符串
     */
    public static String formatNow(DateStyle style) {
        return format(new Date(), style);
    }

    // ==================== 格式转换：字符串 → 字符串 ====================

    /**
     * 将日期字符串从一种格式转换为另一种格式。
     *
     * <p>应用场景：将接口返回的 "20260727" 转换为前端展示用的 "2026-07-27"。
     *
     * @param dateStr 源日期字符串
     * @param from    源格式
     * @param to      目标格式
     * @return 目标格式字符串，失败返回 null
     */
    public static String convert(String dateStr, DateStyle from, DateStyle to) {
        if (dateStr == null || from == null || to == null) {
            return null;
        }
        return convert(dateStr, from.getValue(), to.getValue());
    }

    /**
     * 将日期字符串从一种格式转换为另一种格式（使用自定义格式字符串）。
     */
    public static String convert(String dateStr, String fromPattern, String toPattern) {
        Date date = parse(dateStr, fromPattern);
        return date != null ? format(date, toPattern) : null;
    }

    // ==================== 字段获取 ====================

    public static int getYear(Date date)   { return getInteger(date, Calendar.YEAR); }
    public static int getMonth(Date date)  { return getInteger(date, Calendar.MONTH) + 1; }
    public static int getDay(Date date)    { return getInteger(date, Calendar.DATE); }
    public static int getHour(Date date)   { return getInteger(date, Calendar.HOUR_OF_DAY); }
    public static int getMinute(Date date) { return getInteger(date, Calendar.MINUTE); }
    public static int getSecond(Date date) { return getInteger(date, Calendar.SECOND); }

    public static int getYear(String dateStr)   { return getYear(parse(dateStr)); }
    public static int getMonth(String dateStr)  { return getMonth(parse(dateStr)); }
    public static int getDay(String dateStr)    { return getDay(parse(dateStr)); }
    public static int getHour(String dateStr)   { return getHour(parse(dateStr)); }
    public static int getMinute(String dateStr) { return getMinute(parse(dateStr)); }
    public static int getSecond(String dateStr) { return getSecond(parse(dateStr)); }

    private static int getInteger(Date date, int calendarField) {
        if (date == null) {
            return 0;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        return cal.get(calendarField);
    }

    // ==================== 日期加减 ====================

    /**
     * 对日期增加指定年数（可为负数）。
     */
    public static Date addYears(Date date, int amount)   { return add(date, Calendar.YEAR, amount); }
    /**
     * 对日期增加指定月数（可为负数）。
     *
     * <p>应用场景：计算合同到期日、还款日等。
     */
    public static Date addMonths(Date date, int amount)  { return add(date, Calendar.MONTH, amount); }
    /**
     * 对日期增加指定天数（可为负数）。
     *
     * <p>应用场景：计算明天/昨天、N天后提醒。
     */
    public static Date addDays(Date date, int amount)    { return add(date, Calendar.DATE, amount); }
    public static Date addHours(Date date, int amount)   { return add(date, Calendar.HOUR_OF_DAY, amount); }
    public static Date addMinutes(Date date, int amount) { return add(date, Calendar.MINUTE, amount); }
    public static Date addSeconds(Date date, int amount) { return add(date, Calendar.SECOND, amount); }

    private static Date add(Date date, int calendarField, int amount) {
        if (date == null) {
            return null;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(calendarField, amount);
        return cal.getTime();
    }

    // ==================== 间隔计算 ====================

    /**
     * 计算两个日期相差的天数（d1 - d2）。
     */
    public static long intervalDays(Date d1, Date d2) {
        return interval(d1, d2) / (24 * 60 * 60 * 1000);
    }

    /**
     * 计算两个日期相差的小时数（d1 - d2）。
     */
    public static long intervalHours(Date d1, Date d2) {
        return interval(d1, d2) / (60 * 60 * 1000);
    }

    /**
     * 计算两个日期相差的分钟数（d1 - d2）。
     */
    public static long intervalMinutes(Date d1, Date d2) {
        return interval(d1, d2) / (60 * 1000);
    }

    private static long interval(Date d1, Date d2) {
        if (d1 == null || d2 == null) {
            return 0;
        }
        return d1.getTime() - d2.getTime();
    }

    // ==================== 星期 ====================

    /**
     * 获取星期几（1=周一，7=周日）。
     */
    public static int getDayOfWeek(Date date) {
        if (date == null) {
            return 0;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        int dow = cal.get(Calendar.DAY_OF_WEEK) - 1;
        return dow == 0 ? 7 : dow;
    }

    /**
     * 获取中文星期，如"星期一"。
     */
    public static String getDayOfWeekCn(Date date) {
        String[] weekDays = {"", "星期一", "星期二", "星期三", "星期四", "星期五", "星期六", "星期日"};
        return weekDays[getDayOfWeek(date)];
    }

    // ==================== 边界值 ====================

    /**
     * 获取当天开始时刻（00:00:00.000）。
     */
    public static Date beginOfDay(Date date) {
        if (date == null) return null;
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    /**
     * 获取当天结束时刻（23:59:59.999）。
     */
    public static Date endOfDay(Date date) {
        if (date == null) return null;
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTime();
    }

    /**
     * 获取当月第一天。
     *
     * <p>应用场景：月度报表统计起止日期计算。
     */
    public static Date beginOfMonth(Date date) {
        if (date == null) return null;
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    /**
     * 获取当月最后一天。
     */
    public static Date endOfMonth(Date date) {
        if (date == null) return null;
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTime();
    }

    /**
     * 获取当年第一天。
     */
    public static Date beginOfYear(Date date) {
        if (date == null) return null;
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.set(Calendar.DAY_OF_YEAR, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    // ==================== 判断 ====================

    /**
     * 判断是否为闰年。
     */
    public static boolean isLeapYear(int year) {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
    }

    /**
     * 判断两个日期是否同一天。
     */
    public static boolean isSameDay(Date d1, Date d2) {
        if (d1 == null || d2 == null) {
            return false;
        }
        return getYear(d1) == getYear(d2)
                && getMonth(d1) == getMonth(d2)
                && getDay(d1) == getDay(d2);
    }

    // ==================== 快捷方法 ====================

    /** 获取今天的日期字符串（yyyy-MM-dd）。 */
    public static String today() {
        return format(new Date(), DateStyle.YYYY_MM_DD);
    }

    /** 获取当前的日期时间字符串（yyyy-MM-dd HH:mm:ss）。 */
    public static String now() {
        return format(new Date(), DateStyle.YYYY_MM_DD_HH_MM_SS);
    }

    /** 获取今天的 Date 对象（精确到天，时分秒归零）。 */
    public static Date todayDate() {
        return beginOfDay(new Date());
    }

    // ==================== 内部：自动识别格式 ====================

    /**
     * 自动识别日期字符串对应的 DateStyle。
     * 遍历所有非 showOnly 的枚举，精确匹配后选最优格式。
     */
    static DateStyle getDateStyle(String dateStr) {
        if (dateStr == null) {
            return null;
        }
        Map<Long, DateStyle> map = new HashMap<>();
        List<Long> timestamps = new ArrayList<>();
        for (DateStyle style : DateStyle.values()) {
            if (style.isShowOnly()) {
                continue;
            }
            try {
                ParsePosition pos = new ParsePosition(0);
                Date date = getDateFormat(style.getValue()).parse(dateStr, pos);
                if (date != null && pos.getIndex() == dateStr.length()) {
                    timestamps.add(date.getTime());
                    map.put(date.getTime(), style);
                }
            } catch (Exception ignored) {
            }
        }
        long bestTimestamp = getAccurateDate(timestamps);
        return bestTimestamp != 0 ? map.get(bestTimestamp) : null;
    }

    /**
     * 从多个候选时间戳中选择最精确的。
     * 比较两两之间的最小差值，选取最小差值中绝对值最大的那个时间戳。
     */
    private static long getAccurateDate(List<Long> timestamps) {
        if (timestamps == null || timestamps.isEmpty()) {
            return 0;
        }
        if (timestamps.size() == 1) {
            return timestamps.get(0);
        }
        long minDiff = Long.MAX_VALUE;
        long bestTimestamp = 0;
        for (int i = 0; i < timestamps.size(); i++) {
            for (int j = i + 1; j < timestamps.size(); j++) {
                long diff = Math.abs(timestamps.get(i) - timestamps.get(j));
                if (diff < minDiff) {
                    minDiff = diff;
                    bestTimestamp = Math.abs(timestamps.get(i)) > Math.abs(timestamps.get(j))
                            ? timestamps.get(i) : timestamps.get(j);
                }
            }
        }
        return bestTimestamp;
    }
}
