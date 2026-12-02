package com.linkpay.gateway.message;

import com.alibaba.fastjson2.JSONObject;

/**
 * HTTP/JSON 报文的协议中立适配器。
 *
 * <p>
 * 与 {@link Iso8583Message}（整型字段号模型）不同，JSON 报文以<b>字符串键</b>组织数据，
 * 因此本类以 {@link JSONObject} 为核心，提供语义化的键值访问
 * （{@link #getString(String)} / {@link #put(String, Object)}）。
 * </p>
 *
 * <p>
 * 仍然实现 {@link Message} 以保持协议适配层接口统一（接口的 MTI/字段号语义对 JSON 无直接对应，
 * 仅作最小占位实现），但 cashup 渠道的业务代码应优先使用本类的 JSON 专属方法，
 * 而非 {@code getField(int)} 这类 8583 形状的方法。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public class JsonMessage implements Message {

	/** 承载的 JSON 数据 */
	private final JSONObject body;

	public JsonMessage() {
		this.body = new JSONObject();
	}

	public JsonMessage(JSONObject body) {
		this.body = body == null ? new JSONObject() : body;
	}

	/**
	 * 暴露底层 JSON 对象。
	 *
	 * @return JSON 数据
	 */
	public JSONObject unwrap() {
		return body;
	}

	/**
	 * 获取字符串值。
	 *
	 * @param key JSON 键
	 * @return 值，不存在返回 null
	 */
	public String getString(String key) {
		return body.getString(key);
	}

	/**
	 * 获取整型值。
	 *
	 * @param key JSON 键
	 * @return 值，不存在返回 null
	 */
	public Integer getInteger(String key) {
		return body.getInteger(key);
	}

	/**
	 * 获取布尔值。
	 *
	 * @param key JSON 键
	 * @return 值，不存在返回 null
	 */
	public Boolean getBoolean(String key) {
		return body.getBoolean(key);
	}

	/**
	 * 获取嵌套对象。
	 *
	 * @param key JSON 键
	 * @return 嵌套对象，不存在返回 null
	 */
	public JSONObject getJSONObject(String key) {
		return body.getJSONObject(key);
	}

	/**
	 * 写入键值。
	 *
	 * @param key JSON 键
	 * @param value 值
	 * @return 本对象（链式）
	 */
	public JsonMessage put(String key, Object value) {
		body.put(key, value);
		return this;
	}

	/**
	 * 判断是否包含键。
	 *
	 * @param key JSON 键
	 * @return 包含返回 true
	 */
	public boolean containsKey(String key) {
		return body.containsKey(key);
	}

	public String toJSONString() {
		return body.toJSONString();
	}

	@Override
	public String getMti() {
		return null;
	}

	@Override
	public void setMti(String mti) {
		// JSON 报文无语义等价的 MTI，留空
	}

	@Override
	public boolean hasField(int field) {
		return false;
	}

	@Override
	public String getField(int field) {
		return null;
	}

	@Override
	public void setField(int field, String value) {
		// 字段号模型对 JSON 无意义，忽略
	}

	@Override
	public void setField(int field, byte[] value) {
		// 字段号模型对 JSON 无意义，忽略
	}

	@Override
	public void unset(int field) {
		// 字段号模型对 JSON 无意义，忽略
	}

	@Override
	public void unset(int[] fields) {
		// 字段号模型对 JSON 无意义，忽略
	}
}
