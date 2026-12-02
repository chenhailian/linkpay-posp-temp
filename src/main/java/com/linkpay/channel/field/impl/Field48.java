package com.linkpay.channel.field.impl;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jpos.iso.ISOUtil;

import com.linkpay.channel.field.abs.AbstractFieldInter;

/**
 * 构造第48域的信息<br/>
 * 目前只有开店宝使用了48域
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-10-21 上午2:07:25
 */
public class Field48 extends AbstractFieldInter {

	/**
	 * 构造方法
	 */
	public Field48(Map<String, String> descMap) {
		setSubFieldDesc(descMap);
	}

	@Override
	public Map<String, String> str2map(String value) throws Exception {
		int index = 0;
		int length = value.length();
		Map<String, String> param = new HashMap<String, String>();
		do {
			String key = value.substring(index, index + 2);
			String len = value.substring(index + 2, index + 4);
			int lenInt = Integer.parseInt(len, 16);
			String result = value.substring(index + 4, index + 4 + lenInt * 2);
			index = index + 4 + lenInt * 2;
			result = new String(ISOUtil.hex2byte(result));
			param.put(key, result);
		} while (index < length);
		return param;
	}

	@Override
	public byte[] map2byte(Map<String, String> param) throws Exception {
		StringBuffer sb = new StringBuffer();
		List<String> keyList = new ArrayList<String>(param.keySet());
		Collections.sort(keyList);
		for (String key : keyList) {
			String value = param.get(key);
			String len = Integer.toHexString(value.length());
			if (len.length() % 2 == 1) {
				len = "0" + len;
			}
			sb.append(key);
			sb.append(len);
			sb.append(ISOUtil.byte2hex(value.getBytes(StandardCharsets.UTF_8)));
		}
		return ISOUtil.hex2byte(sb.toString());
	}

}
