package com.linkpay.channel.field.abs;

import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import org.jpos.iso.ISOUtil;

import com.linkpay.channel.field.FieldInter;

/**
 * 字段解析的抽象类
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-10-19 下午7:31:56
 */
public abstract class AbstractFieldInter implements FieldInter {

	/**
	 * 字段的中文说明
	 */
	protected Map<String, String> descMap;

	/**
	 * 设置字段的中文说明
	 *
	 * @param map
	 */
	protected void setSubFieldDesc(Map<String, String> descMap) {
		this.descMap = descMap;
	}

	/**
	 * 打印各个子域的信息
	 *
	 * @param value
	 *            整个域的字符串格式的值
	 */
	@Override
	public String dump(String value) throws Exception {
		return dumpSubFieldInfo(value, 0, null);
	}

	/**
	 * 打印各个子域的信息
	 *
	 * @param content
	 *            整个域的值
	 * @param keyLen
	 *            键的长度，不足后面补空格
	 * @return
	 * @throws Exception
	 */
	public String dumpSubFieldInfo(String content, int keyLen, Map<String, FieldInter> inter) throws Exception {
		Map<String, String> param = str2map(content);
		Set<String> set = param.keySet();
		Iterator<String> it = set.iterator();
		StringBuffer sb = new StringBuffer();
		while (it.hasNext()) {
			String key = it.next();
			String value = param.get(key);
			sb.append("\t[");
			if (keyLen > 0) {
				key = ISOUtil.padright(key, keyLen, ' ');
			}
			sb.append(key);
			sb.append("] [");
			sb.append(value);
			if (descMap != null) {
				sb.append("][");
				sb.append(descMap.get(key));
			}
			sb.append("]\r\n");
			if(inter != null && inter.containsKey(key)){
				sb.append(inter.get(key).dump(value).replaceAll("\t", "\t\t"));
			}
		}
		return sb.toString();
	}

}
