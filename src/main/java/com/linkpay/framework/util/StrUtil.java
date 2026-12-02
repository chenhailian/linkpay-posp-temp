package com.linkpay.framework.util;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * @项目: framework
 * @说明: 数据操作的工具类<br/>
 * @作者: CHAN
 * @时间: 2020-6-17 下午8:52:50
 */
public class StrUtil {

	/**
	 * 判断对象是否为空
	 *
	 * @param obj
	 * @return
	 */
	public static boolean isEmpty(Object obj) {
		if (obj == null) {
			return true;
		}
		String str = obj.toString().trim();
		if (str.equals("") || str.equalsIgnoreCase("null") || str.equalsIgnoreCase("undefined")) {
			return true;
		}
		return false;
	}

	/**
	 * 判断字符串是否为数字
	 *
	 * @param str
	 * @return
	 */
	public static boolean isInteger(String str) {
		Pattern pattern = Pattern.compile("^[-\\+]?[\\d]*$");
		return pattern.matcher(str).matches();
	}

	/**
	 * 判断是否为正数
	 *
	 * @param str
	 * @return
	 */
	public static boolean isBigDecimal(String str) {
		Pattern pattern = Pattern.compile("^\\+?[0-9][.0-9]*$");
		return pattern.matcher(str).matches();
	}

	/**
	 * 将MAP转成字符串<br/>
	 * 键名按照ASC码表的顺序进行排列,且区分大小写。
	 *
	 * @param param
	 * @return
	 * @throws Exception
	 */
	public static String map2str(Map<String, String> param) throws Exception {
		List<String> keys = new ArrayList<String>(param.keySet());
		Collections.sort(keys);
		StringBuffer sb = new StringBuffer();
		for (String key : keys) {
			sb.append(key);
			sb.append("=");
			sb.append(param.get(key));
			sb.append("&");
		}
		sb.setLength(sb.length() - 1);
		return sb.toString();
	}

	/**
	 * 有序的map转字符串
	 *
	 * @param param
	 * @return
	 * @throws Exception
	 */
	public static String link2str(LinkedHashMap<String, String> param) throws Exception {
		StringBuffer sb = new StringBuffer();
		for (Map.Entry<String, String> entry : param.entrySet()) {
			sb.append(entry.getKey());
			sb.append("=");
			sb.append(entry.getValue());
			sb.append("&");
		}
		sb.setLength(sb.length() - 1);
		return sb.toString();
	}

	/**
	 * 将MAP转成字符串<br/>
	 * 键名按照ASC码表的顺序进行排列,不区分大小写。
	 *
	 * @param param
	 * @return
	 * @throws Exception
	 */
	public static String map2strByNoCase(Map<String, String> param) throws Exception {
		List<String> keys = new ArrayList<String>(param.keySet());
		Collections.sort(keys, String.CASE_INSENSITIVE_ORDER);
		StringBuffer sb = new StringBuffer();
		for (String key : keys) {
			sb.append(key);
			sb.append("=");
			sb.append(param.get(key));
			sb.append("&");
		}
		sb.setLength(sb.length() - 1);
		return sb.toString();
	}

	/**
	 * 将MAP转成字符串
	 *
	 * @param param
	 *            数据信息
	 * @param ignoreNull
	 *            是否需要忽略空值
	 * @param encode
	 *            是否需要进行URL编码
	 * @param encoding
	 *            【选填项】URL编码的字符编码(当encode不为空的时候，为必填。例如：GBK或者UTF-8)
	 * @return
	 * @throws Exception
	 */
	public static String map2str(Map<String, String> param, boolean ignoreNull, boolean encode, String encoding) throws Exception {
		return map2str(param, ignoreNull, encode, "=", "&", encoding);
	}

	/**
	 * 将MAP转成字符串
	 *
	 * @param param
	 *            数据信息
	 * @param ignoreNull
	 *            是否需要忽略空值
	 * @param encode
	 *            是否需要进行URL编码
	 * @param splitChar
	 *            键与值之间的分隔符，一般用=。
	 * @param unionChar
	 *            各个字段的链接字符。一般用&。
	 * @param encoding
	 *            【选填项】URL编码的字符编码(当encode不为空的时候，为必填。例如：GBK或者UTF-8)
	 * @return
	 * @throws Exception
	 */
	public static String map2str(Map<String, String> param, boolean ignoreNull, boolean encode, String splitChar, String unionChar, String encoding) throws Exception {
		List<String> keys = new ArrayList<String>(param.keySet());
		Collections.sort(keys);
		StringBuffer sb = new StringBuffer();
		for (String key : keys) {
			String value = param.get(key);
			if (ignoreNull && StrUtil.isEmpty(value)) {// 需要忽略空值
				continue;
			}
			sb.append(key);
			sb.append(splitChar);
			if (encode) {
				sb.append(URLEncoder.encode(value, encoding));
			} else {
				sb.append(value);
			}
			sb.append(unionChar);
		}
		sb.setLength(sb.length() - 1);
		return sb.toString();
	}



	/**
	 * 字节数组转十六进制
	 *
	 * @param data
	 * @return
	 */
	public static String byte2hex(byte[] data) {
		StringBuilder sb = new StringBuilder(data.length * 2);
		for (byte b : data) {
			int v = b & 0xff;
			if (v < 16) {
				sb.append('0');
			}
			sb.append(Integer.toHexString(v));
		}
		return sb.toString().toUpperCase();
	}

	/**
	 * 十六进制转字节数组
	 *
	 * @param hex
	 * @return
	 */
	public static byte[] hex2byte(String hex) {
		int len = hex.length();
		byte[] bytes = new byte[len / 2];
		for (int i = 0; i < len; i += 2) {
			bytes[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4) + Character.digit(hex.charAt(i + 1), 16));
		}
		return bytes;
	}

	/**
	 * 格式化手机号码集合
	 *
	 * @param value
	 * @param min
	 * @param max
	 * @return
	 * @throws Exception
	 */
	public static String formatPhoneList(String value, int min, int max) throws Exception {
		if (StrUtil.isEmpty(value)) {
			if (min <= 0) {
				return "";
			} else {
				throw new Exception("手机号码不能为空");
			}
		}
		String result = value.trim();
		result = result.replaceAll(" ", "");
		result = result.replaceAll("，", ",");

		if (result.endsWith(",")) {
			result = result.substring(0, result.length() - 1);
		}
		if (result.startsWith(",")) {
			result = result.substring(1);
		}
		String[] info = result.split(",");
		Set<String> list = new HashSet<String>();
		for (String phone : info) {
			if (!ValidUtil.isMobile(phone)) {
				throw new Exception("手机号码[" + phone + "]有误");
			}
			list.add(phone);
		}
		int dataCount = list.size();
		if (dataCount > max) {
			throw new Exception("手机号码数量不能超过" + max + "个");
		}
		if (dataCount < min) {
			throw new Exception("手机号码数量不能少于" + min + "个");
		}
		StringBuffer sb = new StringBuffer();
		for (String phone : list) {
			sb.append(",");
			sb.append(phone);
		}
		result = sb.toString();
		return result.substring(1);
	}
}
