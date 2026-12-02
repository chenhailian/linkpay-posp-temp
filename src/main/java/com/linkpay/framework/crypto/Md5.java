package com.linkpay.framework.crypto;

import java.io.File;
import java.io.FileInputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import com.linkpay.framework.util.StrUtil;

public class Md5 {


	/**
	 * 进行MD5加密
	 *
	 * @param plainText
	 * @return
	 * @throws Exception
	 */
	public static String encrypt(String plainText) throws Exception {
		return encrypt(plainText, StandardCharsets.UTF_8);
	}

	/**
	 * 进行MD5加密
	 *
	 * @param plainText
	 * @param encoding
	 * @return
	 * @throws Exception
	 */
	public static String encrypt(String plainText, Charset encoding) throws Exception {
		byte[] data = plainText.getBytes(encoding);
		MessageDigest md = MessageDigest.getInstance("md5");
		byte[] result = md.digest(data);
		return StrUtil.byte2hex(result);
	}

	/**
	 * 对文件进行MD5
	 *
	 * @param file
	 * @return
	 * @throws Exception
	 */
	public static String encrypt(File file) throws Exception {
		byte[] b = null;
		byte[] result = null;
		FileInputStream fis = null;
		try {
			b = new byte[1024];
			fis = new FileInputStream(file);
			MessageDigest md5Digest = MessageDigest.getInstance("MD5");
			int length;
			while ((length = fis.read(b)) != -1) {
				md5Digest.update(b, 0, length);
			}
			result = md5Digest.digest();
			return StrUtil.byte2hex(result);
		} catch (Exception e) {
			throw e;
		} finally {
			if (fis != null) {
				fis.close();
				fis = null;
			}
			result = null;
			b = null;
		}
	}
}
