package com.unnoy.util.crypto;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Base64 编解码工具类，支持标准 Base64 和 URL 安全的 Base64。
 *
 * <p>适用场景：
 * <ul>
 *   <li>将二进制数据（如图片字节、加密结果）转为可传输的字符串</li>
 *   <li>URL 参数中传递二进制数据时使用 URL 安全模式</li>
 * </ul>
 */
public final class Base64Util {

    private Base64Util() {
    }

    private static final Base64.Encoder ENCODER = Base64.getEncoder();
    private static final Base64.Decoder DECODER = Base64.getDecoder();
    private static final Base64.Encoder URL_ENCODER = Base64.getUrlEncoder();
    private static final Base64.Decoder URL_DECODER = Base64.getUrlDecoder();

    // ==================== 编码 ====================

    /**
     * 对字符串进行 Base64 编码（UTF-8）。
     *
     * <p>应用场景：对 JSON 字符串编码后传输。
     */
    public static String encode(String str) {
        if (str == null) {
            return null;
        }
        return ENCODER.encodeToString(str.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 对字节数组进行 Base64 编码。
     */
    public static String encode(byte[] data) {
        if (data == null) {
            return null;
        }
        return ENCODER.encodeToString(data);
    }

    /**
     * URL 安全的 Base64 编码（用 - 和 _ 替代 + 和 /，去掉末尾 =）。
     *
     * <p>应用场景：将加密后的数据放入 URL 参数中传递。
     */
    public static String encodeSafe(String str) {
        if (str == null) {
            return null;
        }
        return URL_ENCODER.encodeToString(str.getBytes(StandardCharsets.UTF_8));
    }

    // ==================== 解码 ====================

    /**
     * 对 Base64 字符串解码，返回原始字符串（UTF-8）。
     */
    public static String decode(String str) {
        if (str == null) {
            return null;
        }
        return new String(DECODER.decode(str), StandardCharsets.UTF_8);
    }

    /**
     * 对 Base64 字符串解码，返回字节数组。
     *
     * <p>应用场景：解码加密结果得到二进制数据。
     */
    public static byte[] decodeToBytes(String str) {
        if (str == null) {
            return null;
        }
        return DECODER.decode(str);
    }

    /**
     * 对 Base64 字符串解码，返回字节数组（URL 安全模式）。
     */
    public static byte[] decodeToBytesSafe(String str) {
        if (str == null) {
            return null;
        }
        return URL_DECODER.decode(str);
    }
}
