package com.linkpay.channel.field;

import java.util.Map;

/**
 * 字段解析的接口
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-10-19 下午7:26:28
 */
public interface FieldInter {

	/**
	 * 打印各个子域的信息
	 *
	 * @param value
	 * @return
	 * @throws Exception
	 */
	public String dump(String value) throws Exception;

	/**
	 * 解析各个子域的信息
	 *
	 * @param value
	 * @return
	 * @throws Exception
	 */
	public Map<String, String> str2map(String value) throws Exception;

	/**
	 * 将子域拼接成字符串(字节数组格式)
	 *
	 * @param param
	 * @return
	 * @throws Exception
	 */
	public byte[] map2byte(Map<String, String> param) throws Exception;

}
