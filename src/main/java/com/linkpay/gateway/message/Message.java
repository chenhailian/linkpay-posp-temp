package com.linkpay.gateway.message;

/**
 * 协议中立的报文抽象。
 *
 * <p>
 * 领域编排层只依赖本接口操作报文，不再 import {@code org.jpos.iso.ISOMsg}，
 * 从而把「协议编解码」收窄为接入层的内部实现细节。
 * </p>
 *
 * <p>
 * 采用与 ISO8583 兼容的「整型字段号」作为取值键：
 * <ul>
 * <li>{@code getField(int)} / {@code setField(int, String)} 按字段号读写；</li>
 * <li>HTTP/JSON 渠道可通过自己的 {@link com.linkpay.gateway.codec.MessageCodec}
 *     把字段号码映射为自定义 JSON 键，复用一个统一的领域字段模型；</li>
 * <li>{@link #getMti()} / {@link #setMti(String)} 表达消息类型（MTI）。</li>
 * </ul>
 * </p>
 *
 * <p>
 * 实现方：8583 渠道由 {@code Iso8583Message} 包装 {@code ISOMsg}；
 * 未来的 JSON/XML/Proto 渠道各自实现本接口。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public interface Message {

	/**
	 * 获取消息类型（MTI，如 {@code 0200}）。
	 *
	 * @return 消息类型，可为 null
	 */
	String getMti();

	/**
	 * 设置消息类型（MTI）。
	 *
	 * @param mti 消息类型
	 */
	void setMti(String mti);

	/**
	 * 判断是否包含指定字段。
	 *
	 * @param field 字段号
	 * @return 包含返回 true
	 */
	boolean hasField(int field);

	/**
	 * 获取指定字段的字符串值。
	 *
	 * @param field 字段号
	 * @return 字段值，不存在返回 null
	 */
	String getField(int field);

	/**
	 * 设置指定字段的值。
	 *
	 * @param field 字段号
	 * @param value 字段值
	 */
	void setField(int field, String value);

	/**
	 * 设置指定字段的原始字节值。
	 *
	 * @param field 字段号
	 * @param value 原始字节
	 */
	void setField(int field, byte[] value);

	/**
	 * 移除指定字段。
	 *
	 * @param field 字段号
	 */
	void unset(int field);

	/**
	 * 批量移除字段。
	 *
	 * @param fields 字段号数组
	 */
	void unset(int[] fields);
}
