package com.unnoy.util.crypto;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * AES 对称加密工具类，支持 AES-128/192/256 加解密，结果以 Base64 字符串返回。
 *
 * <p>适用场景：
 * <ul>
 *   <li>敏感配置信息（如数据库密码）的加密存储</li>
 *   <li>前后端之间敏感数据的加密传输</li>
 * </ul>
 *
 * <p>密钥格式：Base64 字符串，方便在配置文件中存储。
 * 算法模式：AES/ECB/PKCS5Padding（简单场景适用），如需更高安全请改用 AES/CBC/PKCS5Padding。
 */
public final class AESUtil {

    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/ECB/PKCS5Padding";
    private static final int DEFAULT_KEY_SIZE = 128; // JDK 8 默认支持 128 位

    private AESUtil() {
    }

    /**
     * 生成随机 AES 密钥。
     *
     * <p>应用场景：系统初始化时生成密钥并保存到配置文件中。
     *
     * @return Base64 编码的密钥字符串
     */
    public static String generateKey() {
        try {
            KeyGenerator keyGen = KeyGenerator.getInstance(ALGORITHM);
            keyGen.init(DEFAULT_KEY_SIZE, new SecureRandom());
            SecretKey key = keyGen.generateKey();
            return Base64.getEncoder().encodeToString(key.getEncoded());
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("AES algorithm not available", e);
        }
    }

    /**
     * 加密字符串，返回 Base64 编码的密文。
     *
     * <p>应用场景：加密密码后存入数据库。
     *
     * @param data 明文
     * @param key  Base64 编码的密钥
     * @return Base64 编码的密文
     */
    public static String encrypt(String data, String key) {
        if (data == null || key == null) {
            return null;
        }
        try {
            byte[] result = encrypt(data.getBytes(StandardCharsets.UTF_8), key);
            return result != null ? Base64.getEncoder().encodeToString(result) : null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 加密字节数组，返回加密后的字节数组。
     */
    public static byte[] encrypt(byte[] data, String key) {
        if (data == null || key == null) {
            return null;
        }
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, getKeySpec(key));
            return cipher.doFinal(data);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 解密 Base64 密文，返回明文。
     *
     * <p>应用场景：读取加密的配置值。
     *
     * @param encryptedData Base64 编码的密文字符串
     * @param key           Base64 编码的密钥
     * @return 明文字符串
     */
    public static String decrypt(String encryptedData, String key) {
        if (encryptedData == null || key == null) {
            return null;
        }
        try {
            byte[] data = Base64.getDecoder().decode(encryptedData);
            byte[] result = decrypt(data, key);
            return result != null ? new String(result, StandardCharsets.UTF_8) : null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 解密字节数组，返回明文字节数组。
     */
    public static byte[] decrypt(byte[] encryptedData, String key) {
        if (encryptedData == null || key == null) {
            return null;
        }
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, getKeySpec(key));
            return cipher.doFinal(encryptedData);
        } catch (Exception e) {
            return null;
        }
    }

    private static SecretKeySpec getKeySpec(String base64Key) {
        byte[] keyBytes = Base64.getDecoder().decode(base64Key);
        return new SecretKeySpec(keyBytes, ALGORITHM);
    }
}
