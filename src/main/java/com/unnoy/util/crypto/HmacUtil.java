package com.unnoy.util.crypto;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

/**
 * HMAC 消息认证码工具类，支持 HmacSHA1 和 HmacSHA256 算法。
 *
 * <p>适用场景：
 * <ul>
 *   <li>API 签名验证（如微信支付、阿里云 API 的签名）</li>
 *   <li>安全的消息认证，确保数据未被篡改且来自合法源</li>
 * </ul>
 */
public final class HmacUtil {

    private HmacUtil() {
    }

    /**
     * 计算 HmacSHA1 摘要。
     *
     * <p>应用场景：OAuth 1.0 签名、旧版第三方 API 签名。
     *
     * @param data 待签名数据
     * @param key  密钥
     * @return 十六进制小写摘要字符串
     */
    public static String hmacSHA1(String data, String key) {
        return hmac(data, key, "HmacSHA1");
    }

    /**
     * 计算 HmacSHA256 摘要。
     *
     * <p>应用场景：微信支付 V3 API 签名、JWT 令牌签名。
     *
     * @param data 待签名数据
     * @param key  密钥
     * @return 十六进制小写摘要字符串
     */
    public static String hmacSHA256(String data, String key) {
        return hmac(data, key, "HmacSHA256");
    }

    /**
     * 计算 HmacSHA256 摘要（data 为字节数组）。
     *
     * <p>应用场景：对原始二进制数据进行签名。
     */
    public static String hmacSHA256(byte[] data, String key) {
        return hmac(data, key, "HmacSHA256");
    }

    // ==================== 内部方法 ====================

    private static String hmac(String data, String key, String algorithm) {
        if (data == null || key == null) {
            return null;
        }
        return hmac(data.getBytes(StandardCharsets.UTF_8), key, algorithm);
    }

    private static String hmac(byte[] data, String key, String algorithm) {
        if (data == null || key == null) {
            return null;
        }
        try {
            Mac mac = Mac.getInstance(algorithm);
            SecretKeySpec keySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), algorithm);
            mac.init(keySpec);
            return MD5Util.bytesToHex(mac.doFinal(data));
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(algorithm + " algorithm not available", e);
        } catch (InvalidKeyException e) {
            throw new RuntimeException("Invalid key for " + algorithm, e);
        }
    }
}
