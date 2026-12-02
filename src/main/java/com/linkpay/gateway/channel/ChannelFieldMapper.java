package com.linkpay.gateway.channel;

import java.util.Map;

/**
 * 渠道字段映射 SPI。
 *
 * <p>
 * 将原本耦合在 {@code AbstractHandler} 中的「字段编解码」职责剥离为独立可插拔组件，
 * 负责领域业务数据与渠道报文私有域（如 8583 的 46/48/62 域及其子域）之间的双向映射。
 * </p>
 *
 * <p>
 * 字段映射天然与渠道私有格式强绑定（TLV、固定位、带前缀等），
 * 因此本接口按「字段号分发」暴露编解码能力，由各渠道实现内部处理其私有格式差异。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public interface ChannelFieldMapper {

	/**
	 * 将领域侧字段集合编码为报文指定域的字符串值。
	 *
	 * @param field 字段号（如 46 / 48 / 62）
	 * @param values 领域侧字段名 → 值的映射（键名沿用渠道子域标识，如 "PI"、"C1"、"FF02"）
	 * @return 编码后的字段字符串（hex 或原始格式，由渠道约定）
	 * @throws Exception 编码失败
	 */
	String build(int field, Map<String, String> values) throws Exception;

	/**
	 * 将报文指定域的字符串值解析为领域侧字段集合。
	 *
	 * @param field 字段号（如 46 / 48 / 62）
	 * @param value 字段原始字符串值
	 * @return 领域侧字段名 → 值的映射
	 * @throws Exception 解析失败
	 */
	Map<String, String> parse(int field, String value) throws Exception;
}
