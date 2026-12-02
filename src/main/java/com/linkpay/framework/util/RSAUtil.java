package com.linkpay.framework.util;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayOutputStream;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;
import java.util.Base64;

/**
 * RSA加密工具类
 */
public class RSAUtil {

    // RSA算法名称
    private static final String RSA_ALGORITHM = "RSA";

    // 填充方式
    private static final String TRANSFORMATION = "RSA/ECB/PKCS1Padding";

    /**
     * RSA加密
     * @param data 待加密的字符串数据
     * @param base64PublicKey Base64编码的公钥
     * @return Base64编码的加密结果
     * @throws Exception 加密过程中的异常
     */
    public static String encrypt(String data, String base64PublicKey) throws Exception {
        // 获取公钥对象
        PublicKey publicKey = getPublicKey(base64PublicKey);

        // 获取Cipher实例并初始化
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);

        // 执行加密
        byte[] encryptedBytes = cipher.doFinal(data.getBytes("UTF-8"));

        // 返回Base64编码的加密结果
        return Base64.getEncoder().encodeToString(encryptedBytes);
    }

    /**
     * 根据Base64编码的公钥字符串获取PublicKey对象
     * @param base64PublicKey Base64编码的公钥
     * @return PublicKey对象
     * @throws Exception 密钥解析异常
     */
    private static PublicKey getPublicKey(String base64PublicKey) throws Exception {
        // 解码Base64字符串
        byte[] keyBytes = Base64.getDecoder().decode(base64PublicKey);

        // 创建X509编码密钥规范
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);

        // 获取密钥工厂
        KeyFactory keyFactory = KeyFactory.getInstance(RSA_ALGORITHM);

        // 生成公钥
        return keyFactory.generatePublic(keySpec);
    }

    /**
     * RSA加密（支持长文本分段加密）
     * @param data 待加密的字符串数据
     * @param base64PublicKey Base64编码的公钥
     * @param maxEncryptBlock 最大加密块大小（根据密钥长度调整）
     * @return Base64编码的加密结果
     * @throws Exception 加密过程中的异常
     */
    public static String encryptLongText(String data, String base64PublicKey, int maxEncryptBlock) throws Exception {
        if (data == null || data.isEmpty()) {
            return "";
        }

        // 获取公钥对象
        PublicKey publicKey = getPublicKey(base64PublicKey);

        // 获取Cipher实例并初始化
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);

        byte[] dataBytes = data.getBytes("UTF-8");
        int inputLen = dataBytes.length;

        // 使用ByteArrayOutputStream收集所有加密后的字节
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int offset = 0;

        try {
            while (offset < inputLen) {
                int blockLength = Math.min(inputLen - offset, maxEncryptBlock);
                byte[] encryptedBlock = cipher.doFinal(dataBytes, offset, blockLength);
                // 将加密后的字节写入输出流（不要对单个块进行Base64编码）
                out.write(encryptedBlock);
                offset += blockLength;
            }

            // 将所有加密字节整体进行Base64编码
            byte[] allEncryptedBytes = out.toByteArray();
            return Base64.getEncoder().encodeToString(allEncryptedBytes);

        } finally {
            out.close();
        }
    }

    /**
     * RSA加密（自动处理长文本，针对1024位密钥）
     * @param data 待加密的字符串数据
     * @param base64PublicKey Base64编码的公钥
     * @return Base64编码的加密结果
     * @throws Exception 加密过程中的异常
     */
    public static String encryptAuto(String data, String base64PublicKey) throws Exception {
        // 1024位密钥的最大加密块为117字节（PKCS1Padding填充占用11字节）
        // 计算公式: 密钥长度(字节) - 11 = 1024/8 - 11 = 117
        return encryptLongText(data, base64PublicKey, 117);
    }

    /**
     * RSA私钥解密（对应encryptAuto的解密方法）
     *
     * @param encryptedData Base64编码的加密数据
     * @param base64PrivateKey Base64编码的私钥
     * @return 解密后的原始字符串
     * @throws Exception 解密过程中的异常
     */
    public static String decryptAuto(String encryptedData, String base64PrivateKey) throws Exception {
        // 1024位密钥的最大解密块为128字节（密钥长度）
        // 计算公式: 密钥长度(字节) = 1024/8 = 128
        return decryptLongText(encryptedData, base64PrivateKey, 128);
    }

    /**
     * RSA私钥解密（支持长文本分段解密）
     *
     * @param encryptedData Base64编码的加密数据
     * @param base64PrivateKey Base64编码的私钥
     * @param maxDecryptBlock 最大解密块大小（密钥长度）
     * @return 解密后的原始字符串
     * @throws Exception 解密过程中的异常
     */
    public static String decryptLongText(String encryptedData, String base64PrivateKey, int maxDecryptBlock) throws Exception {
        if (encryptedData == null || encryptedData.isEmpty()) {
            return "";
        }

        // 获取私钥对象
        PrivateKey privateKey = getPrivateKey(base64PrivateKey);

        // 获取Cipher实例并初始化
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, privateKey);

        // Base64解码加密数据
        byte[] encryptedBytes = Base64.getDecoder().decode(encryptedData);
        int inputLen = encryptedBytes.length;

        // 使用ByteArrayOutputStream收集所有解密后的字节
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int offset = 0;

        try {
            while (offset < inputLen) {
                int blockLength = Math.min(inputLen - offset, maxDecryptBlock);
                byte[] decryptedBlock = cipher.doFinal(encryptedBytes, offset, blockLength);
                out.write(decryptedBlock);
                offset += blockLength;
            }

            byte[] allDecryptedBytes = out.toByteArray();
            return new String(allDecryptedBytes, "UTF-8");

        } finally {
            out.close();
        }
    }

    /**
     * 根据Base64编码的私钥字符串获取PrivateKey对象
     *
     * @param base64PrivateKey Base64编码的私钥
     * @return PrivateKey对象
     * @throws Exception 密钥解析异常
     */
    private static PrivateKey getPrivateKey(String base64PrivateKey) throws Exception {
        // 解码Base64字符串
        byte[] keyBytes = Base64.getDecoder().decode(base64PrivateKey);

        // 创建PKCS8编码密钥规范
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);

        // 获取密钥工厂
        KeyFactory keyFactory = KeyFactory.getInstance(RSA_ALGORITHM);

        // 生成私钥
        return keyFactory.generatePrivate(keySpec);
    }
}
