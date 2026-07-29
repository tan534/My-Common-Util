package com.unnoy.util.string;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 正则表达式工具类，提供正则匹配、分组提取以及常用格式校验。
 *
 * <p>适用场景：表单校验、文本模式匹配、批量内容提取。
 *
 * <p>设计原则：
 * <ul>
 *   <li>高频正则（邮箱、手机号、IP等）预编译为静态 Pattern，提升性能</li>
 *   <li>校验方法返回 boolean，不抛异常</li>
 * </ul>
 */
public final class RegexUtil {

    private RegexUtil() {
    }

    // ==================== 预编译正则 ====================

    /** 邮箱 */
    private static final Pattern EMAIL = Pattern.compile(
            "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
    /** 中国大陆手机号（主流运营商） */
    private static final Pattern MOBILE = Pattern.compile(
            "^1[3-9]\\d{9}$");
    /** IPv4 */
    private static final Pattern IPV4 = Pattern.compile(
            "^((25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\.){3}(25[0-5]|2[0-4]\\d|[01]?\\d\\d?)$");
    /** URL */
    private static final Pattern URL = Pattern.compile(
            "^https?://[\\w\\-]+(\\.[\\w\\-]+)+.*$");
    /** 18位身份证号 */
    private static final Pattern ID_CARD_18 = Pattern.compile(
            "^[1-9]\\d{5}(19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[\\dXx]$");
    /** 邮编 */
    private static final Pattern POSTAL_CODE = Pattern.compile("^\\d{6}$");

    // ==================== 正则匹配 ====================

    /**
     * 判断输入字符串是否能被正则完整匹配。
     *
     * <p>应用场景：校验输入的电子邮箱或者手机号是否符合格式。
     *
     * @param input 待校验的字符串
     * @param regex 正则表达式
     * @return 是否匹配
     */
    public static boolean isMatch(String input, String regex) {
        if (input == null || regex == null) {
            return false;
        }
        return Pattern.matches(regex, input);
    }

    /**
     * 返回正则表达式的第一个匹配结果。
     *
     * <p>应用场景：提取日志中的第一个IP地址。
     *
     * @param input 源字符串
     * @param regex 正则表达式
     * @return 第一个匹配的字符串，未匹配返回 null
     */
    public static String matchFirst(String input, String regex) {
        if (input == null || regex == null) {
            return null;
        }
        Matcher matcher = Pattern.compile(regex).matcher(input);
        if (matcher.find()) {
            return matcher.group();
        }
        return null;
    }

    /**
     * 返回正则表达式的所有匹配结果列表。
     *
     * <p>应用场景：提取一段文本中的所有URL。
     *
     * @param input 源字符串
     * @param regex 正则表达式
     * @return 所有匹配结果的列表，无匹配返回空列表
     */
    public static List<String> matchAll(String input, String regex) {
        List<String> result = new ArrayList<>();
        if (input == null || regex == null) {
            return result;
        }
        Matcher matcher = Pattern.compile(regex).matcher(input);
        while (matcher.find()) {
            result.add(matcher.group());
        }
        return result;
    }

    /**
     * 返回正则匹配中指定捕获组的第一个结果。
     *
     * <p>应用场景：提取 "价格:99.80元" 中括号捕获的数字部分。
     *
     * @param input 源字符串
     * @param regex 包含捕获组的正则表达式
     * @param group 捕获组编号（1-based）
     * @return 捕获组内容，未匹配返回 null
     */
    public static String matchGroup(String input, String regex, int group) {
        if (input == null || regex == null) {
            return null;
        }
        Matcher matcher = Pattern.compile(regex).matcher(input);
        if (matcher.find() && group <= matcher.groupCount()) {
            return matcher.group(group);
        }
        return null;
    }

    // ==================== 常用格式校验 ====================

    /**
     * 校验是否为合法邮箱地址。
     */
    public static boolean isEmail(String input) {
        return input != null && EMAIL.matcher(input).matches();
    }

    /**
     * 校验是否为中国大陆手机号。
     *
     * <p>应用场景：注册登录时的手机号格式校验。
     */
    public static boolean isMobile(String input) {
        return input != null && MOBILE.matcher(input).matches();
    }

    /**
     * 校验是否为合法的 IPv4 地址。
     */
    public static boolean isIP(String input) {
        return input != null && IPV4.matcher(input).matches();
    }

    /**
     * 校验是否为合法的 HTTP/HTTPS URL。
     */
    public static boolean isURL(String input) {
        return input != null && URL.matcher(input).matches();
    }

    /**
     * 校验是否为18位身份证号（仅校验格式，不校验校验位）。
     */
    public static boolean isIdCard18(String input) {
        return input != null && ID_CARD_18.matcher(input).matches();
    }

    /**
     * 校验是否为6位邮政编码。
     */
    public static boolean isPostalCode(String input) {
        return input != null && POSTAL_CODE.matcher(input).matches();
    }
}
