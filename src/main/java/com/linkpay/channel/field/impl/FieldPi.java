package com.linkpay.channel.field.impl;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import org.jpos.iso.ISOUtil;

import com.linkpay.channel.field.abs.AbstractFieldInter;

/**
 * 解析第46域信息的时候，PI子标签的解析器<br/>
 * 目前只有在开店宝通道中才用到
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-10-19 下午8:16:29
 */
public class FieldPi extends AbstractFieldInter {

	/**
	 * 构造方法
	 */
	public FieldPi(Map<String, String> descMap) {
		setSubFieldDesc(descMap);
	}

	@Override
	public Map<String, String> str2map(String value) throws Exception {
		int index = 0;
		value = new String(ISOUtil.hex2byte(value));
		int length = value.length();
		Map<String, String> param = new HashMap<String, String>();
		do {
			String key = value.substring(index, index + 2);
			String len = value.substring(index + 2, index + 4);
			int lenInt = Integer.parseInt(len, 16);
			String content = value.substring(index + 4, index + 4 + lenInt);
			index = index + 4 + lenInt;
			param.put(key, content);
		} while (index < length);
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
			String len = Integer.toHexString(value.length());
			if (len.length() % 2 == 1) {
				len = "0" + len;
			}
			sb.append(key);
			sb.append(len);
			sb.append(value);
		}
		return sb.toString().getBytes();
	}

}
