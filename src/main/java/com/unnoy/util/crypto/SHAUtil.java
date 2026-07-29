package com.unnoy.util.crypto;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * SHA 哈希工具类，支持 SHA-1、SHA-256、SHA-512 摘要计算。
 *
 * <p>适用场景：
 * <ul>
 *   <li>密码哈希存储（推荐 SHA-256 及以上，加盐）</li>
 *   <li>数字签名中的消息摘要</li>
 *   <li>文件完整性校验（比 MD5 更安全）</li>
 * </ul>
 */
public final class SHAUtil {

    private SHAUtil() {
    }

    // ==================== SHA-1 ====================

    /** 计算字符串的 SHA-1 值（40位十六进制）。 */
    public static String sha1(String input) {
        return sha(input, "SHA-1");
    }

    // ==================== SHA-256 ====================

    /** 计算字符串的 SHA-256 值（64位十六进制）。 */
    public static String sha256(String input) {
        return sha(input, "SHA-256");
    }

    /** 计算文件的 SHA-256 值。 */
    public static String sha256(File file) {
        return sha(file, "SHA-256");
    }

    /** 计算输入流的 SHA-256 值。 */
    public static String sha256(InputStream is) {
        return sha(is, "SHA-256");
    }

    // ==================== SHA-512 ====================

    /** 计算字符串的 SHA-512 值（128位十六进制）。 */
    public static String sha512(String input) {
        return sha(input, "SHA-512");
    }

    // ==================== 内部方法 ====================

    private static String sha(String input, String algorithm) {
        if (input == null) {
            return null;
        }
        try {
            MessageDigest digest = MessageDigest.getInstance(algorithm);
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return MD5Util.bytesToHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(algorithm + " algorithm not available", e);
        }
    }

    private static String sha(File file, String algorithm) {
        if (file == null || !file.exists()) {
            return null;
        }
        try (FileInputStream fis = new FileInputStream(file)) {
            return sha(fis, algorithm);
        } catch (IOException e) {
            return null;
        }
    }

    private static String sha(InputStream is, String algorithm) {
        if (is == null) {
            return null;
        }
        try {
            MessageDigest digest = MessageDigest.getInstance(algorithm);
            byte[] buffer = new byte[8192];
            int len;
            while ((len = is.read(buffer)) != -1) {
                digest.update(buffer, 0, len);
            }
            return MD5Util.bytesToHex(digest.digest());
        } catch (IOException | NoSuchAlgorithmException e) {
            return null;
        }
    }
}
