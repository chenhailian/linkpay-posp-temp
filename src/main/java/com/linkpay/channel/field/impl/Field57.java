package com.linkpay.channel.field.impl;

import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import org.jpos.iso.ISOUtil;

import com.linkpay.channel.field.abs.AbstractFieldInter;
import com.linkpay.framework.util.StrUtil;

/**
 * 解析第57域的信息<br/>
 * 目前只有山西易联的通道使用了本57域的信息<br/>
 * 用于存储版本，机身号和手续费等相关信息<br/>
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-10-19 下午7:40:36
 */
public class Field57 extends AbstractFieldInter {

//	/**
//	 * 构造方法
//	 */
//	public Field57(Map<String, String> descMap) {
//		setSubFieldDesc(descMap);
//	}
//
//	@Override
//	public Map<String, String> str2map(String value) throws Exception {
//		if (value.startsWith("54")) {
//			value = new String(StrUtil.hex2byte(value));
//		}
//		int index = 0;
//		int length = value.length();
//		Map<String, String> param = new HashMap<String, String>();
//		do {
//			String key = value.substring(index, index + 2);
//			index = index + 2;
//			String len = value.substring(index, index + 3);
//			int lenInt = Integer.parseInt(len);
//			index = index + 3;
//			String result = value.substring(index, index + lenInt);
//			index = index + lenInt;
//			param.put(key, result);
//		} while (index < length);
//		return param;
//	}
//
//	@Override
//	public byte[] map2byte(Map<String, String> param) throws Exception {
//		Set<String> set = param.keySet();
//		Iterator<String> it = set.iterator();
//		StringBuffer sb = new StringBuffer();
//		try {
//			while (it.hasNext()) {
//				String key = it.next();
//				String value = param.get(key);
//				sb.append(key);
//				sb.append(ISOUtil.padleft(String.valueOf(value.length()), 3, '0'));
//				sb.append(value);
//			}
//			return sb.toString().getBytes();
//		} catch (Exception e) {
//			throw e;
//		}
//	}
	/**
	 * 字符编码
	 */
	private Charset encoding;

	/**
	 * 构造方法
	 */
	public Field57(Charset encoding, Map<String, String> descMap) {
		this.encoding = encoding;
		setSubFieldDesc(descMap);
	}

	@Override
	public Map<String, String> str2map(String value) throws Exception {
		int index = 0;
		int length = value.length();
		Map<String, String> param = new HashMap<String, String>();
		do {
			String key = value.substring(index, index + 4);
			if ("F".equalsIgnoreCase(key.substring(1, 2))) {
				index = index + 4;
			} else {
				key = key.substring(0, 2);
				index = index + 2;
			}
			String len = value.substring(index, index + 2);
			if ("82".equals(len)) {
				len = value.substring(index + 2, index + 6);
				index = index + 6;
			} else {
				index = index + 2;
			}
			int lenInt = Integer.parseInt(len, 16);
			String result = value.substring(index, index + 2 * lenInt);
			result = new String(ISOUtil.hex2byte(result), encoding);
			index = index + 2 * lenInt;
			param.put(key, result);
		} while (index < length);
		return param;
	}

	@Override
	public byte[] map2byte(Map<String, String> param) throws Exception {
		Set<String> set = param.keySet();
		Iterator<String> it = set.iterator();
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		try {
			while (it.hasNext()) {
				String key = it.next();
				String value = param.get(key);
				byte[] valByte = value.getBytes(encoding);
				byte[] lenByte = null;
				if (valByte.length < 128) {
					lenByte = new byte[] { (byte) valByte.length };
				} else {
					lenByte = new byte[] { (byte) 0x82, 0x00, (byte) valByte.length };
				}
				byte[] keyByte = StrUtil.hex2byte(key);
				baos.write(keyByte);
				baos.write(lenByte);
				baos.write(valByte);
			}
			return baos.toByteArray();
		} catch (Exception e) {
			throw e;
		} finally {
			baos.close();
			baos = null;
		}
	}

}
