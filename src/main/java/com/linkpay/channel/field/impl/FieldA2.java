package com.linkpay.channel.field.impl;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import org.jpos.iso.ISOUtil;

import com.linkpay.channel.field.abs.AbstractFieldInter;

/**
 * 解析第46域信息的时候，A2子标签的解析器<br/>
 * 目前在燎原的46域中有使用，畅捷的59域中有使用。
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-10-19 下午8:16:29
 */
public class FieldA2 extends AbstractFieldInter {

	/**
	 * 构造方法
	 */
	public FieldA2(Map<String, String> descMap) {
		setSubFieldDesc(descMap);
	}

	@Override
	public Map<String, String> str2map(String value) throws Exception {
		int index = 0;
		int total = value.length();
		Map<String, String> param = new HashMap<String, String>();
		do {
			String key = value.substring(index, index + 4);
			String len = value.substring(index + 4, index + 10);
			int length = Integer.parseInt(new String(ISOUtil.hex2byte(len)));
			String result = value.substring(index + 10, index + 10 + length * 2);
			index = index + 10 + length * 2;
			key = new String(ISOUtil.hex2byte(key));
			if (!"03".equals(key)) {
				result = new String(ISOUtil.hex2byte(result));
			}
			param.put(key, result);
		} while (index < total);
		return param;
	}

	@Override
	public byte[] map2byte(Map<String, String> param) throws Exception {
		StringBuffer sb = new StringBuffer();
		Set<String> set = param.keySet();
		Iterator<String> it = set.iterator();
		while (it.hasNext()) {
			String key = it.next();
			String value = param.get(key);
			sb.append(ISOUtil.byte2hex(key.getBytes()));
			String length = "000";
			if ("03".equals(key)) {
				length += String.valueOf(value.length() / 2);
			} else {
				length += String.valueOf(value.length());
			}
			length = length.substring(length.length() - 3);
			sb.append(ISOUtil.byte2hex(length.getBytes()));
			if ("03".equals(key)) {
				sb.append(value);
			} else {
				sb.append(ISOUtil.byte2hex(value.getBytes()));
			}
		}
		return ISOUtil.hex2byte(sb.toString());
	}

}
