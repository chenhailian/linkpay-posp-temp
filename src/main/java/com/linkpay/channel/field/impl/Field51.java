package com.linkpay.channel.field.impl;

import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import org.jpos.iso.ISOUtil;

import com.linkpay.framework.util.StrUtil;
import com.linkpay.channel.field.abs.AbstractFieldInter;

/**
 * 解析第51域的信息<br/>
 * 目前只有燎原和畅捷的通道使用了本51域的信息<br/>
 * 燎原的51域用于存储交易时的POS机的机身号和订单号等信息<br/>
 * 畅捷的51域用于存储交易时的相关信息<br/>
 * 对于字符编码，目前只有燎原的51域使用了UTF-8编码，其它的均为GBK。<br/>
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-10-19 下午7:40:36
 */
public class Field51 extends AbstractFieldInter {

	/**
	 * 字符编码
	 */
	private Charset encoding;

	/**
	 * 构造方法
	 */
	public Field51(Charset encoding, Map<String, String> descMap) {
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
