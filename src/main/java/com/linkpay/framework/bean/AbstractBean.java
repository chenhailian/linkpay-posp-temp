package com.linkpay.framework.bean;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import com.linkpay.framework.util.Config;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;

/**
 * @项目: framework
 * @说明: 实体BEAN的抽象类<br/>
 * @作者: CHAN
 * @时间: 2020-6-17 下午7:16:20
 */
public abstract class AbstractBean {

	/**
	 * 加密类型-姓名
	 */
	protected int DATA_TYPE_NAME = 1;
	/**
	 * 加密类型-手机号码
	 */
	protected int DATA_TYPE_MOBILE = 2;
	/**
	 * 加密类型-身份证号
	 */
	protected int DATA_TYPE_CERTNO = 3;
	/**
	 * 加密类型-银行卡号
	 */
	protected int DATA_TYPE_CARDNO = 4;
	/**
	 * 是否允许字段加密
	 */
	protected boolean enableEncrypt = Config.getBoolean("FIELD-ENCRYPT", true);

	/**
	 * 数据加密
	 *
	 * @param dataType
	 * @param value
	 * @return
	 */
	protected String encrypt(int dataType, String value) {
		if(!enableEncrypt){
			return value;
		}
		if (value == null) {
			return null;
		}
		value = value.trim();
		if ("".equals(value)) {
			return "";
		}
		int length = value.length();
		if (DATA_TYPE_NAME == dataType) {// 对姓名进行加密
			if (length == 1) {
				return value;
			} else if (length == 2) {
				return value.substring(0, 1) + "*";
			} else {
				StringBuffer sb = new StringBuffer();
				sb.append(value.substring(0, 1));
				for (int i = 0; i < length - 2; i++) {
					sb.append("*");
				}
				sb.append(value.substring(length - 1));
				return sb.toString();
			}
		} else if (DATA_TYPE_MOBILE == dataType) {// 对手机号进行加密
			if (length == 11) {
				StringBuffer sb = new StringBuffer();
				sb.append(value.substring(0, 3));
				sb.append("****");
				sb.append(value.substring(length - 4));
				return sb.toString();
			} else {
				return value;
			}
		} else if (DATA_TYPE_CERTNO == dataType) {// 对身份证号码进行加密
			if (length == 18) {
				StringBuffer sb = new StringBuffer();
				sb.append(value.substring(0, 6));
				sb.append("**********");
				sb.append(value.substring(length - 2));
				return sb.toString();
			} else if (length == 15) {
				StringBuffer sb = new StringBuffer();
				sb.append(value.substring(0, 6));
				sb.append("*******");
				sb.append(value.substring(length - 2));
				return sb.toString();
			} else {
				return value;
			}
		} else if (DATA_TYPE_CARDNO == dataType) {// 对银行卡号进行加密
			if (length > 10) {
				StringBuffer sb = new StringBuffer();
				sb.append(value.substring(0, 6));
				for (int i = 0; i < length - 10; i++) {
					sb.append("*");
				}
				sb.append(value.substring(length - 4));
				return sb.toString();
			} else {
				if (length > 5) {
					StringBuffer sb = new StringBuffer();
					sb.append(value.substring(0, 3));
					for (int i = 0; i < length - 5; i++) {
						sb.append("*");
					}
					sb.append(value.substring(length - 2));
					return sb.toString();
				} else {
					return value;
				}
			}
		} else {
			return value;
		}
	}

	/**
	 * 获取数据明文
	 * @param fieldName
	 * @return
	 */
	public String getPlainValue(String fieldName) {
		try {
			Field field = this.getClass().getDeclaredField(fieldName);
			field.setAccessible(true);//允许访问私有属性
			return (String) field.get(this);
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	/**
	 * 判断实体对象是否实现了某个方法
	 *
	 * @param methodName
	 * @return
	 */
	public boolean containMethod(String methodName) {
		Method[] array = this.getClass().getDeclaredMethods();
		for (Method method : array) {
			if (method.getName().equals(methodName)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * 以json的格式展示实体BEAN的内容
	 */
	@Override
	public String toString() {
		return JSON.toJSONString(this);
	}

}
