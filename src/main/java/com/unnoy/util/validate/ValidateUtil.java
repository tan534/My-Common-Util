package com.unnoy.util.validate;

import com.unnoy.util.string.RegexUtil;
import com.unnoy.util.string.StringUtil;

import java.util.Collection;

/**
 * 参数校验工具类，提供断言式的参数校验方法（不通过则抛出 IllegalArgumentException），
 * 以及委托 {@link RegexUtil} 的常用格式校验方法。
 *
 * <p>适用场景：
 * <ul>
 *   <li>Service 层入参校验，不符合预期时快速失败（fail-fast）</li>
 *   <li>在后端进行格式校验（邮箱、手机号、身份证等）</li>
 * </ul>
 *
 * <p>设计原则：
 * <ul>
 *   <li>notXxx 方法校验不通过抛 IllegalArgumentException 带自定义消息</li>
 *   <li>isXxx 方法返回 boolean，委托 RegexUtil 实现，保持格式正则集中维护</li>
 * </ul>
 */
public final class ValidateUtil {

    private ValidateUtil() {
    }

    // ==================== 断言校验（抛异常） ====================

    /**
     * 断言对象不为 null。
     *
     * <p>应用场景：校验方法入参，防止 NPE。
     *
     * @param obj     待校验对象
     * @param message 校验失败时的错误消息
     */
    public static void notNull(Object obj, String message) {
        if (obj == null) {
            throw new IllegalArgumentException(message);
        }
    }

    /**
     * 断言字符串不为空串（null 或 ""）。
     */
    public static void notEmpty(String str, String message) {
        if (StringUtil.isEmpty(str)) {
            throw new IllegalArgumentException(message);
        }
    }

    /**
     * 断言字符串不为空白（null、""或仅空白字符）。
     *
     * <p>应用场景：校验用户名、密码等必填文本字段。
     */
    public static void notBlank(String str, String message) {
        if (StringUtil.isBlank(str)) {
            throw new IllegalArgumentException(message);
        }
    }

    /**
     * 断言集合不为 null 且不为空。
     */
    public static void notEmpty(Collection<?> coll, String message) {
        if (coll == null || coll.isEmpty()) {
            throw new IllegalArgumentException(message);
        }
    }

    /**
     * 断言布尔条件为 true。
     *
     * <p>应用场景：业务规则校验，如 "金额必须大于0"、"状态必须为待审核"。
     */
    public static void isTrue(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }

    // ==================== 格式校验（委托 RegexUtil） ====================

    /**
     * 校验是否为合法邮箱地址。
     */
    public static boolean isEmail(String input) {
        return RegexUtil.isEmail(input);
    }

    /**
     * 校验是否为中国大陆手机号。
     */
    public static boolean isMobile(String input) {
        return RegexUtil.isMobile(input);
    }

    /**
     * 校验是否为18位身份证号。
     */
    public static boolean isIdCard(String input) {
        return RegexUtil.isIdCard18(input);
    }

    /**
     * 校验是否为合法的 HTTP/HTTPS URL。
     */
    public static boolean isUrl(String input) {
        return RegexUtil.isURL(input);
    }
}
