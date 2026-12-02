package com.linkpay.framework.crypto;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.SecretKeySpec;

import com.linkpay.framework.util.StrUtil;

/**
 * DES加解密
 *
 * @project framework
 * @author CHAN
 * @date 2024-7-22 下午2:35:41
 */
public class Des {

	/**
	 * 获取3DES加解密的标准密钥
	 *
	 * @param key
	 *            密钥
	 * @return
	 * @throws Exception
	 */
	private static byte[] standardKey(byte[] key) throws Exception {
		if (key == null) {
			throw new Exception("密钥不能为空");
		}
		byte[] result = new byte[24];
		if (key.length == 8) {
			System.arraycopy(key, 0, result, 0, key.length);
			System.arraycopy(key, 0, result, key.length, key.length);
			System.arraycopy(key, 0, result, 2 * key.length, key.length);
			return result;
		} else if (key.length == 16) {
			System.arraycopy(key, 0, result, 0, key.length);
			System.arraycopy(key, 0, result, key.length, key.length / 2);
			return result;
		} else if (key.length == 24) {
			return key;
		} else {
			throw new Exception("密钥的长度[" + key.length + "]有误,期望值[8/16/24]");
		}
	}

	/**
	 * 3DES加密<br/>
	 * 密钥的长度和明文数据的长度可以不一致，但是都只能为8/16/24字节。
	 *
	 * @param key
	 *            密钥
	 * @param data
	 *            明文数据
	 * @see #decrypt(byte[], byte[]) 对应的解密方法
	 * @return
	 * @throws Exception
	 */
	public static byte[] encrypt(byte[] key, byte[] data) throws Exception {
		byte[] keybyte = standardKey(key);
		SecretKey deskey = new SecretKeySpec(keybyte, "DESede");
		Cipher c1 = Cipher.getInstance("DESede/ECB/NoPadding");
		c1.init(Cipher.ENCRYPT_MODE, deskey);
		return c1.doFinal(data);
	}

	/**
	 * DES加密
	 *
	 * @param key
	 *            加密的密钥，最少8个字节，且只有前8个字节有效。不限制编码。
	 * @param plainText
	 *            加密的数据，不限制长度，也不限制编码
	 * @param encoding
	 *            涉及的字符编码
	 * @see #decrypt(String, String, String) 对应的解密方法
	 * @throws Exception
	 */
	public static String encrypt(String key, String plainText, Charset encoding) throws Exception {
		byte[] src = null;
		byte[] result = null;
		try {
			src = plainText.getBytes(encoding);
			SecureRandom random = new SecureRandom();
			DESKeySpec desKey = new DESKeySpec(key.getBytes(encoding));
			SecretKeyFactory keyFactory = SecretKeyFactory.getInstance("DES");
			SecretKey securekey = keyFactory.generateSecret(desKey);
			Cipher cipher = Cipher.getInstance("DES");
			cipher.init(Cipher.ENCRYPT_MODE, securekey, random);
			result = cipher.doFinal(src);
			return StrUtil.byte2hex(result);
		} catch (Exception e) {
			throw e;
		} finally {
			src = null;
			result = null;
		}
	}

	/**
	 * 3DES解密<br/>
	 * 密钥的长度和密文数据的长度可以不一致，但是都只能为8/16/24字节。
	 *
	 * @param key
	 *            密钥
	 * @param data
	 *            密文数据
	 * @see #encrypt(byte[], byte[]) 对应的加密方法
	 * @return
	 * @throws Exception
	 */
	public static byte[] decrypt(byte[] key, byte[] data) throws Exception {
		byte[] keybyte = standardKey(key);
		SecretKey deskey = new SecretKeySpec(keybyte, "DESede");
		Cipher c1 = Cipher.getInstance("DESede/ECB/NoPadding");
		c1.init(Cipher.DECRYPT_MODE, deskey);
		return c1.doFinal(data);
	}

	/**
	 * DES解密
	 *
	 * @param key
	 *            解密的密钥，最少8个字节，且只有前8个字节有效。不限制编码。
	 * @param cipherText
	 *            解密的数据，不限制长度
	 * @param encoding
	 *            涉及的字符编码
	 * @see #encrypt(String, String, Charset) 对应的加密方法
	 * @throws Exception
	 */
	public static String decrypt(String key, String cipherText, Charset encoding) throws Exception {
		byte[] src = null;
		byte[] result = null;
		try {
			src = StrUtil.hex2byte(cipherText);
			SecureRandom random = new SecureRandom();
			DESKeySpec desKey = new DESKeySpec(key.getBytes(encoding));
			SecretKeyFactory keyFactory = SecretKeyFactory.getInstance("DES");
			SecretKey securekey = keyFactory.generateSecret(desKey);
			Cipher cipher = Cipher.getInstance("DES");
			cipher.init(Cipher.DECRYPT_MODE, securekey, random);
			result = cipher.doFinal(src);
			return new String(result, encoding);
		} catch (Exception e) {
			throw e;
		} finally {
			src = null;
			result = null;
		}
	}

	public static void main(String[] args) throws Exception {
		//EA684510357A5CD3F7C9A9CF0D5D4257
		System.out.println(encrypt("12345678", "1721636129606", StandardCharsets.UTF_8));
		System.out.println(decrypt("12345678", "86F5CE338A07829F0FE235DADEF5B7D3", StandardCharsets.UTF_8));
	}

}
