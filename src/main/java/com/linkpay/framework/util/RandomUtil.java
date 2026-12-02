package com.linkpay.framework.util;

/**
 * @项目: framework
 * @说明: <br/>
 * @作者: CHAN
 * @时间: 2020-12-28 下午1:11:01
 */
public class RandomUtil {
	/**
	 * 相似的字符
	 */
	private static final char[] SIMILAR = new char[] { '0', 'O', 'o', 'Q', '1', 'I', 'l', 'u', 'v', 'b', '6', 'B', '8', '9', 'g', 'U', 'V' };
	/**
	 * 不相似的字符
	 */
	private static final char[] UNSIMILAR = new char[] { 'a', 'c', 'd', 'e', 'f', 'h', 'j', 'k', 'm', 'n', 'p', 'q', 'r', 's', 't', 'w', 'x', 'y', '2', '3', '4', '5', '7' };
	/**
	 * DES密钥的字符
	 */
	private static final char[] DES = new char[] { '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F' };

	/**
	 * 获取随机的相似的字符
	 *
	 * @param length
	 * @return
	 */
	public static String getSimilarString(int length) {
		StringBuffer sb = new StringBuffer();
		for (int i = 0; i < length; i++) {
			int index = (int) (SIMILAR.length * Math.random());
			sb.append(String.valueOf(SIMILAR[index]));
		}
		return sb.toString();
	}

	/**
	 * 获取随机的不相似的字符
	 *
	 * @param length
	 * @return
	 */
	public static String getUnSimilarString(int length) {
		StringBuffer sb = new StringBuffer();
		for (int i = 0; i < length; i++) {
			int index = (int) (UNSIMILAR.length * Math.random());
			sb.append(String.valueOf(UNSIMILAR[index]));
		}
		return sb.toString();
	}

	/**
	 * 获取指定长度的DES密钥
	 *
	 * @param length
	 * @return
	 */
	public static String getDesKey(int length) {
		StringBuffer sb = new StringBuffer();
		for (int i = 0; i < length; i++) {
			int index = (int) (DES.length * Math.random());
			sb.append(String.valueOf(DES[index]));
		}
		return sb.toString();
	}
}
