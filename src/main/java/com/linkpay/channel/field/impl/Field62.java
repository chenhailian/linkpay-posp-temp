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
 * 解析62域的信息<br/>
 * 目前只有开店宝的通道有使用该域，用于保存基站定位信息
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-10-21 上午2:12:41
 */
public class Field62 extends AbstractFieldInter {

	/**
	 * 构造方法
	 */
	public Field62(Map<String, String> descMap) {
		setSubFieldDesc(descMap);
	}

	@Override
	public Map<String, String> str2map(String value) throws Exception {
		int index = 0;
		int length = value.length();
		Map<String, String> param = new HashMap<String, String>();
		do {
			String key = value.substring(index, index + 4);
			String len = value.substring(index + 4, index + 6);
			int lenInt = Integer.parseInt(len);
			String result = value.substring(index + 6, index + 6 + lenInt * 2);
			index = index + 6 + lenInt * 2;
			result = new String(ISOUtil.hex2byte(result));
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
				byte[] valByte = value.getBytes();
				String lenStr = ISOUtil.padleft(String.valueOf(valByte.length), 2, '0');
				baos.write(StrUtil.hex2byte(key));
				baos.write(StrUtil.hex2byte(lenStr));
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
