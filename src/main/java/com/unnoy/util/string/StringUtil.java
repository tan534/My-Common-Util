package com.unnoy.util.string;

import java.util.*;

/**
 * 字符串处理工具类，提供判空、默认值、类型转换、字符串与集合互转、子串提取、字符判断、随机字符串等常用操作。
 *
 * <p>适用场景：日常开发中几乎所有需要对字符串做判空、转换、提取、拼接的场景。
 *
 * <p>设计原则：
 * <ul>
 *   <li>所有转换方法（toInt/toLong/toDouble等）失败时返回安全默认值，不抛异常</li>
 *   <li>判空方法覆盖 CharSequence，兼容 String/StringBuilder/StringBuffer</li>
 * </ul>
 */
public final class StringUtil {

    private StringUtil() {
    }

    /** 默认分隔符：逗号 */
    public static final String LIST_TOSTRING_SEPARATOR = ",";

    // ==================== 判空 ====================

    /**
     * 判断字符串是否为 null 或长度为 0。
     *
     * <p>应用场景：校验参数、处理可能为空的入参。
     *
     * @param cs 待判断的字符序列
     * @return true 表示为 null 或空字符串
     */
    public static boolean isEmpty(CharSequence cs) {
        return cs == null || cs.length() == 0;
    }

    /**
     * 判断字符串是否非 null 且长度大于 0。
     */
    public static boolean isNotEmpty(CharSequence cs) {
        return !isEmpty(cs);
    }

    /**
     * 判断字符串是否为 null、空字符串或仅包含空白字符。
     *
     * <p>应用场景：表单提交校验、配置项有效性检查。
     */
    public static boolean isBlank(CharSequence cs) {
        if (isEmpty(cs)) {
            return true;
        }
        for (int i = 0, len = cs.length(); i < len; i++) {
            if (!Character.isWhitespace(cs.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断字符串是否非 null、非空且包含非空白字符。
     */
    public static boolean isNotBlank(CharSequence cs) {
        return !isBlank(cs);
    }

    /**
     * 判断字符串是否包含可见文本（非 null 且包含非空白字符）。
     */
    public static boolean hasText(CharSequence cs) {
        if (isEmpty(cs)) {
            return false;
        }
        for (int i = 0, len = cs.length(); i < len; i++) {
            if (!Character.isWhitespace(cs.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    // ==================== 默认值 ====================

    /**
     * 如果字符串为 null，返回空字符串 ""，否则返回原字符串。
     *
     * <p>应用场景：拼接字符串时避免出现 "null" 字样。
     */
    public static String defaultString(String str) {
        return str == null ? "" : str;
    }

    /**
     * 如果字符串为 null，返回指定的默认值。
     *
     * <p>应用场景：读取配置项时设置回退值。
     */
    public static String defaultString(String str, String defaultStr) {
        return str == null ? defaultStr : str;
    }

    /**
     * 如果字符串为空白（null、空或仅空白），返回指定的默认值。
     */
    public static String defaultIfBlank(String str, String defaultStr) {
        return isBlank(str) ? defaultStr : str;
    }

    /**
     * 如果字符串为空（null 或空串），返回指定的默认值。
     */
    public static String defaultIfEmpty(String str, String defaultStr) {
        return isEmpty(str) ? defaultStr : str;
    }

    // ==================== 类型转换 ====================

    /**
     * 将字符串转为 int，失败返回 0。
     *
     * <p>应用场景：从请求参数或配置文件读取数值，不确定格式是否正确时安全转换。
     */
    public static int toInt(String str) {
        return toInt(str, 0);
    }

    /**
     * 将字符串转为 int，失败返回指定的默认值。
     */
    public static int toInt(String str, int defaultValue) {
        if (str == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(str);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * 将字符串转为 long，失败返回 0L。
     */
    public static long toLong(String str) {
        return toLong(str, 0L);
    }

    /**
     * 将字符串转为 long，失败返回指定的默认值。
     */
    public static long toLong(String str, long defaultValue) {
        if (str == null) {
            return defaultValue;
        }
        try {
            return Long.parseLong(str);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * 将字符串转为 double，失败返回 0.0。
     *
     * <p>应用场景：解析金额、坐标等浮点数值。
     */
    public static double toDouble(String str) {
        return toDouble(str, 0.0);
    }

    /**
     * 将字符串转为 double，失败返回指定的默认值。
     */
    public static double toDouble(String str, double defaultValue) {
        if (str == null) {
            return defaultValue;
        }
        try {
            return Double.parseDouble(str);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * 将字符串转为 boolean，"true"/"1"/"yes"（忽略大小写）返回 true，其余返回 false。
     *
     * <p>应用场景：解析配置项中的开关值。
     */
    public static boolean toBoolean(String str) {
        if (isEmpty(str)) {
            return false;
        }
        String lower = str.toLowerCase();
        return "true".equals(lower) || "1".equals(lower) || "yes".equals(lower);
    }

    // ==================== 字符串与集合互转 ====================

    /**
     * 将集合元素用分隔符拼接为字符串。
     *
     * <p>应用场景：将 ID 列表拼成逗号分隔字符串，存入数据库或作为参数传递。
     *
     * @param iterable  集合
     * @param separator 分隔符，如 ","
     * @return 拼接后的字符串，集合为 null 时返回 null
     */
    public static String join(Iterable<?> iterable, String separator) {
        if (iterable == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (Object item : iterable) {
            if (first) {
                first = false;
            } else {
                sb.append(separator);
            }
            sb.append(item);
        }
        return sb.toString();
    }

    /**
     * 使用分隔符将字符串拆分为 List。
     *
     * <p>应用场景：解析逗号分隔的多值参数。
     *
     * @param str       源字符串
     * @param separator 分隔符
     * @return 拆分后的列表，源字符串为 null 时返回空列表
     */
    public static List<String> splitToList(String str, String separator) {
        if (str == null) {
            return new ArrayList<>();
        }
        return Arrays.asList(str.split(separator));
    }

    /**
     * 使用默认逗号分隔符将字符串拆分为 List。
     */
    public static List<String> splitToList(String str) {
        return splitToList(str, LIST_TOSTRING_SEPARATOR);
    }

    /**
     * 将形如 "a=1,b=2,c=3" 的字符串转为 Map。
     *
     * <p>应用场景：解析简单的键值对配置字符串。
     *
     * @param str       源字符串
     * @param entrySep  键值对之间的分隔符，如 ","
     * @param kvSep     键与值的分隔符，如 "="
     * @return Map，源字符串为 null 时返回空 Map
     */
    public static Map<String, String> splitToMap(String str, String entrySep, String kvSep) {
        Map<String, String> map = new HashMap<>();
        if (str == null) {
            return map;
        }
        for (String entry : str.split(entrySep)) {
            if (entry.contains(kvSep)) {
                String[] parts = entry.split(kvSep, 2);
                if (parts.length == 2) {
                    map.put(parts[0], parts[1]);
                }
            }
        }
        return map;
    }

    /**
     * 将逗号分隔的字符串转为 SQL IN 子句参数格式，如 "a,b,c" → "'a','b','c'"。
     *
     * <p>应用场景：拼接 SQL 的 IN 条件。
     *
     * @param str 逗号分隔的字符串
     * @return SQL IN 格式字符串，str 为 null 时返回 "''"
     */
    public static String convertForSqlIn(String str) {
        if (isEmpty(str)) {
            return "''";
        }
        StringBuilder sb = new StringBuilder();
        for (String s : str.split(LIST_TOSTRING_SEPARATOR)) {
            sb.append("'").append(s.trim()).append("',");
        }
        if (sb.length() > 3) {
            sb.setLength(sb.length() - 1);
        } else {
            return "''";
        }
        return sb.toString();
    }

    // ==================== 提取与截取 ====================

    /**
     * 从字符串中提取第一段连续数字。
     *
     * <p>应用场景：从 "第12页" 中提取 "12"。
     *
     * @return 提取的数字字符串，不存在则返回空字符串
     */
    public static String extractNumber(String str) {
        if (isEmpty(str)) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        boolean started = false;
        for (char c : str.toCharArray()) {
            if (c >= '0' && c <= '9') {
                sb.append(c);
                started = true;
            } else if (started) {
                break;
            }
        }
        return sb.toString();
    }

    /**
     * 从字符串中提取第一个整数。
     *
     * <p>应用场景：从 "共25件" 中提取 25。
     *
     * @return 提取的整数，不存在则返回 0
     */
    public static int extractFirstInt(String str) {
        String num = extractNumber(str);
        return toInt(num);
    }

    /**
     * 从字符串中提取价格（第一个合法的小数）。
     *
     * <p>应用场景：从 "¥99.80元" 中提取 99.80。
     *
     * @return 提取的金额，不存在则返回 0.0
     */
    public static double extractPrice(String str) {
        if (isEmpty(str)) {
            return 0.0;
        }
        StringBuilder sb = new StringBuilder();
        boolean started = false;
        for (char c : str.toCharArray()) {
            if (c >= '0' && c <= '9') {
                sb.append(c);
                started = true;
            } else if (c == '.') {
                if (!started || sb.indexOf(".") >= 0) {
                    continue;
                }
                sb.append(c);
            } else if (started) {
                break;
            }
        }
        return toDouble(sb.toString());
    }

    /**
     * 截取两个标记之间的字符串（从后往前找，取最后一次出现的标记之间的内容）。
     *
     * <p>应用场景：从文件名 "report_2026_07.xlsx" 中用 head="_" tail="." 提取 "07"。
     *
     * @param str  源字符串
     * @param open 起始标记
     * @param close 结束标记
     * @return 截取结果，未找到返回空串
     */
    public static String substringBetween(String str, String open, String close) {
        if (isEmpty(str)) {
            return "";
        }
        int start = str.lastIndexOf(open);
        int end = str.lastIndexOf(close);
        if (start < 0 || end < 0 || start >= end) {
            return "";
        }
        return str.substring(start + open.length(), end);
    }

    // ==================== 字符类型判断 ====================

    /**
     * 判断字符串是否为纯数字（全部字符都是数字）。
     *
     * <p>应用场景：校验验证码、ID值是否为纯数字。
     */
    public static boolean isNumeric(String str) {
        if (isEmpty(str)) {
            return false;
        }
        for (int i = str.length() - 1; i >= 0; i--) {
            if (!Character.isDigit(str.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断字符串是否包含中文字符。
     *
     * <p>应用场景：匹对国际化场景判断是否需要翻译。
     */
    public static boolean containsChinese(String str) {
        if (isEmpty(str)) {
            return false;
        }
        for (char c : str.toCharArray()) {
            if (isChinese(c)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断单个字符是否为中文汉字（Unicode范围 0x4E00-0x9FFF）。
     */
    public static boolean isChinese(char c) {
        return c >= 0x4E00 && c <= 0x9FFF;
    }

    // ==================== 随机字符串 ====================

    /**
     * 生成指定长度的纯数字随机字符串。
     *
     * <p>应用场景：生成短信验证码、临时密码。
     */
    public static String randomNumeric(int length) {
        return randomString(length, "0123456789");
    }

    /**
     * 生成指定长度的纯字母随机字符串。
     *
     * <p>应用场景：生成临时用户名、随机盐值。
     */
    public static String randomAlpha(int length) {
        return randomString(length, "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ");
    }

    /**
     * 生成指定长度的字母+数字混合随机字符串。
     */
    public static String randomAlphanumeric(int length) {
        return randomString(length, "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ");
    }

    private static String randomString(int length, String source) {
        if (length <= 0) {
            return "";
        }
        Random random = new Random();
        StringBuilder sb = new StringBuilder(length);
        int srcLen = source.length();
        for (int i = 0; i < length; i++) {
            sb.append(source.charAt(random.nextInt(srcLen)));
        }
        return sb.toString();
    }

    // ==================== Unicode 转换 ====================

    /**
     * 将 HTML Unicode 转义序列转为普通字符串。
     *
     * <p>应用场景：处理网页抓取内容中的 "&#x4E2D;&#x6587;" → "中文"。
     *
     * @param unicode HTML Unicode 字符串，支持 "&#x"（十六进制）和 "&#"（十进制）两种格式
     * @return 转换后的字符串
     */
    public static String unicodeToString(String unicode) {
        if (isEmpty(unicode)) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        if (unicode.startsWith("&#x")) {
            String[] hex = unicode.replace("&#x", "").split(";");
            for (String h : hex) {
                if (!h.isEmpty()) {
                    sb.append((char) Integer.parseInt(h, 16));
                }
            }
        } else if (unicode.startsWith("&#")) {
            String[] dec = unicode.replace("&#", "").split(";");
            for (String d : dec) {
                if (!d.isEmpty()) {
                    sb.append((char) Integer.parseInt(d, 10));
                }
            }
        }
        return sb.toString();
    }

    /**
     * 将字符串转为 Unicode 转义序列形式。
     *
     * <p>应用场景：将中文字符编码为 Unicode 以便在特定环境中安全传输。
     */
    public static String stringToUnicode(String str) {
        if (isEmpty(str)) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (char c : str.toCharArray()) {
            sb.append("\\u").append(String.format("%04x", (int) c));
        }
        return sb.toString();
    }
}
