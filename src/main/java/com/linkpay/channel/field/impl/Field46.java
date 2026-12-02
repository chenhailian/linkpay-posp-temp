package com.linkpay.channel.field.impl;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import org.jpos.iso.ISOUtil;

import com.linkpay.framework.util.StrUtil;
import com.linkpay.channel.field.abs.AbstractFieldInter;

/**
 * 解析第46域的信息<br/>
 * 对于燎原通道，46域信息用来保存终端信息，主要使用A2标签(动联额外有A7标签)<br/>
 * 对于开店宝通道，46域用来保存终端信息，使用PI标签<br/>
 * 对于畅捷通道，使用59域代替46域传递银联59域的终端信息<br/>
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-10-19 下午8:16:29
 */
public class Field46 extends AbstractFieldInter {

	/**
	 * 构造方法
	 */
	public Field46(Map<String, String> descMap) {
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
			param.put(key, result);
		} while (index < total);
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
				String length = ISOUtil.padleft(String.valueOf(value.length() / 2), 3, '0');
				byte[] lenByte = length.getBytes();
				baos.write(key.getBytes());
				baos.write(lenByte);
				baos.write(StrUtil.hex2byte(value));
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
