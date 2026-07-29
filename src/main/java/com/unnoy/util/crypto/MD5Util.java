package com.unnoy.util.crypto;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * MD5 加密工具类，支持字符串、文件、流的 MD5 摘要计算。
 *
 * <p>适用场景：
 * <ul>
 *   <li>对密码进行加盐哈希后存储</li>
 *   <li>校验文件完整性（阻止篡改）</li>
 *   <li>生成请求签名中的摘要</li>
 * </ul>
 *
 * <p>注意：MD5 已不建议用于安全场景（碰撞攻击），建议对密码使用加盐 + SHA-256 以上算法。
 */
public final class MD5Util {

    private MD5Util() {
    }

    private static MessageDigest getDigest() {
        try {
            return MessageDigest.getInstance("MD5");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 algorithm not available", e);
        }
    }

    /**
     * 计算字符串的 MD5 值。
     *
     * <p>应用场景：生成缓存 Key 的哈希值。
     *
     * @param input 输入字符串
     * @return 32位小写十六进制字符串
     */
    public static String md5(String input) {
        if (input == null) {
            return null;
        }
        byte[] digest = getDigest().digest(input.getBytes(StandardCharsets.UTF_8));
        return bytesToHex(digest);
    }

    /**
     * 计算加盐字符串的 MD5 值。
     *
     * <p>应用场景：用户密码存储，防止彩虹表攻击。
     *
     * @param input 原始字符串
     * @param salt  盐值
     * @return 32位小写十六进制字符串
     */
    public static String md5(String input, String salt) {
        if (input == null || salt == null) {
            return null;
        }
        return md5(input + salt);
    }

    /**
     * 计算文件的 MD5 值。
     *
     * <p>应用场景：下载文件完整性校验，判断两个文件是否相同。
     *
     * @param file 文件
     * @return 32位小写十六进制字符串
     */
    public static String md5(File file) {
        if (file == null || !file.exists()) {
            return null;
        }
        try (FileInputStream fis = new FileInputStream(file)) {
            return md5(fis);
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * 计算输入流的 MD5 值。
     *
     * <p>应用场景：对上传的文件流直接计算 MD5，无需落盘。
     */
    public static String md5(InputStream is) {
        if (is == null) {
            return null;
        }
        try {
            MessageDigest digest = getDigest();
            byte[] buffer = new byte[8192];
            int len;
            while ((len = is.read(buffer)) != -1) {
                digest.update(buffer, 0, len);
            }
            return bytesToHex(digest.digest());
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * 计算字节数组的 MD5 值。
     */
    public static String md5(byte[] data) {
        if (data == null) {
            return null;
        }
        return bytesToHex(getDigest().digest(data));
    }

    /**
     * 字节数组转十六进制小写字符串。
     */
    static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b & 0xFF));
        }
        return sb.toString();
    }
}
