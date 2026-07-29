package com.unnoy.util.crypto;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * RSA 非对称加密工具类，支持密钥对生成、公钥加密/私钥解密、私钥加密/公钥解密、数字签名与验签。
 *
 * <p>适用场景：
 * <ul>
 *   <li>敏感数据传输（公钥加密，服务端私钥解密）</li>
 *   <li>数字签名（私钥签名，公钥验签）——用于身份认证和数据完整性校验</li>
 *   <li>API 通信中的请求验签</li>
 * </ul>
 *
 * <p>密钥格式：所有密钥均以 Base64 字符串传递和存储。
 * 签名算法：SHA256withRSA。
 */
public final class RSAUtil {

    private static final String ALGORITHM = "RSA";
    private static final String SIGN_ALGORITHM = "SHA256withRSA";
    private static final int DEFAULT_KEY_SIZE = 2048;

    private RSAUtil() {
    }

    /**
     * 生成 RSA 密钥对。
     *
     * <p>应用场景：系统初始化时生成密钥对，公钥分发给调用方，私钥服务端保留。
     *
     * @param keySize 密钥长度，推荐 2048
     * @return 密钥对，包含公钥和私钥的 Base64 字符串
     */
    public static KeyPair generateKeyPair(int keySize) {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance(ALGORITHM);
            generator.initialize(keySize);
            return generator.generateKeyPair();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("RSA algorithm not available", e);
        }
    }

    /**
     * 生成默认 2048 位 RSA 密钥对。
     */
    public static KeyPair generateKeyPair() {
        return generateKeyPair(DEFAULT_KEY_SIZE);
    }

    /**
     * 将公钥转为 Base64 字符串。
     */
    public static String getPublicKeyString(PublicKey publicKey) {
        return Base64.getEncoder().encodeToString(publicKey.getEncoded());
    }

    /**
     * 将私钥转为 Base64 字符串。
     */
    public static String getPrivateKeyString(PrivateKey privateKey) {
        return Base64.getEncoder().encodeToString(privateKey.getEncoded());
    }

    // ==================== 公钥加密 / 私钥解密 ====================

    /**
     * 使用公钥加密数据（Base64 公钥字符串 → Base64 密文）。
     *
     * <p>应用场景：调用方用分发的公钥加密请求敏感数据。
     *
     * @param data      明文字符串
     * @param publicKey Base64 编码的公钥
     * @return Base64 编码的密文
     */
    public static String encryptByPublicKey(String data, String publicKey) {
        if (data == null || publicKey == null) {
            return null;
        }
        try {
            byte[] result = process(data.getBytes(StandardCharsets.UTF_8), publicKey, Cipher.ENCRYPT_MODE, true);
            return result != null ? Base64.getEncoder().encodeToString(result) : null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 使用私钥解密数据（Base64 密文 → 明文）。
     *
     * <p>应用场景：服务端用私钥解密调用方发来的密文。
     *
     * @param encryptedData Base64 编码的密文
     * @param privateKey    Base64 编码的私钥
     * @return 明文字符串
     */
    public static String decryptByPrivateKey(String encryptedData, String privateKey) {
        if (encryptedData == null || privateKey == null) {
            return null;
        }
        try {
            byte[] bytes = Base64.getDecoder().decode(encryptedData);
            byte[] result = process(bytes, privateKey, Cipher.DECRYPT_MODE, false);
            return result != null ? new String(result, StandardCharsets.UTF_8) : null;
        } catch (Exception e) {
            return null;
        }
    }

    // ==================== 私钥加密 / 公钥解密 ====================

    /**
     * 使用私钥加密数据（Base64 私钥 → Base64 密文）。
     *
     * <p>应用场景：在不需要保密但需要认证身份的场合，用私钥加密后公钥解密确认发送方身份。
     *
     * @param data       明文字符串
     * @param privateKey Base64 编码的私钥
     * @return Base64 编码的密文
     */
    public static String encryptByPrivateKey(String data, String privateKey) {
        if (data == null || privateKey == null) {
            return null;
        }
        try {
            byte[] result = process(data.getBytes(StandardCharsets.UTF_8), privateKey, Cipher.ENCRYPT_MODE, false);
            return result != null ? Base64.getEncoder().encodeToString(result) : null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 使用公钥解密数据（Base64 密文 → 明文）。
     */
    public static String decryptByPublicKey(String encryptedData, String publicKey) {
        if (encryptedData == null || publicKey == null) {
            return null;
        }
        try {
            byte[] bytes = Base64.getDecoder().decode(encryptedData);
            byte[] result = process(bytes, publicKey, Cipher.DECRYPT_MODE, true);
            return result != null ? new String(result, StandardCharsets.UTF_8) : null;
        } catch (Exception e) {
            return null;
        }
    }

    // ==================== 签名与验签 ====================

    /**
     * 使用私钥对数据进行签名（SHA256withRSA）。
     *
     * <p>应用场景：API 请求签名，确保请求未被篡改且来自合法调用方。
     *
     * @param data       待签名数据
     * @param privateKey Base64 编码的私钥
     * @return Base64 编码的签名字符串
     */
    public static String sign(String data, String privateKey) {
        if (data == null || privateKey == null) {
            return null;
        }
        try {
            Signature signature = Signature.getInstance(SIGN_ALGORITHM);
            signature.initSign(getPrivateKey(privateKey));
            signature.update(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(signature.sign());
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 使用公钥验证签名。
     *
     * <p>应用场景：服务端用调用方的公钥验证请求签名。
     *
     * @param data      原始数据
     * @param sign      Base64 编码的签名
     * @param publicKey Base64 编码的公钥
     * @return true 表示验签通过
     */
    public static boolean verify(String data, String sign, String publicKey) {
        if (data == null || sign == null || publicKey == null) {
            return false;
        }
        try {
            Signature signature = Signature.getInstance(SIGN_ALGORITHM);
            signature.initVerify(getPublicKey(publicKey));
            signature.update(data.getBytes(StandardCharsets.UTF_8));
            return signature.verify(Base64.getDecoder().decode(sign));
        } catch (Exception e) {
            return false;
        }
    }

    // ==================== 内部方法 ====================

    private static byte[] process(byte[] data, String keyStr, int mode, boolean isPublic)
            throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        Key key = isPublic ? getPublicKey(keyStr) : getPrivateKey(keyStr);
        cipher.init(mode, key);
        return cipher.doFinal(data);
    }

    private static PublicKey getPublicKey(String base64Key) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(base64Key);
        X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
        return KeyFactory.getInstance(ALGORITHM).generatePublic(spec);
    }

    private static PrivateKey getPrivateKey(String base64Key) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(base64Key);
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
        return KeyFactory.getInstance(ALGORITHM).generatePrivate(spec);
    }
}
