package com.linkpay.gateway.channel.impl.kaidianbao;

import java.util.Map;

import com.linkpay.channel.channel.kaidianbao.KaiDianBaoHandler;
import com.linkpay.gateway.channel.ChannelFieldMapper;

/**
 * 开店宝渠道的字段映射器（SPI 实现）。
 *
 * <p>
 * 将开店宝的「字段编解码」职责（46/48/62 域及其子域的构造与解析）
 * 从 {@code KaiDianBaoHandler} 中剥离出来，实现 {@link ChannelFieldMapper}。
 * 内部委托 {@code KaiDianBaoHandler} 的现有字段逻辑，按字段号分发。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public class KaiDianBaoFieldMapper implements ChannelFieldMapper {

	/** 委托的存量字段处理实现 */
	private final KaiDianBaoHandler handler = new KaiDianBaoHandler();

	@Override
	public String build(int field, Map<String, String> values) throws Exception {
		switch (field) {
		case 46:
			return handler.buildField46(values, true);
		case 48:
			return handler.buildField48(values);
		case 62:
			return handler.buildField62(values);
		default:
			throw new IllegalArgumentException("开店宝不支持映射字段[" + field + "]");
		}
	}

	@Override
	public Map<String, String> parse(int field, String value) throws Exception {
		switch (field) {
		case 46:
			return handler.mapFromF46(value);
		case 48:
			return handler.mapFromF48(value);
		case 62:
			return handler.mapFromF62(value);
		default:
			throw new IllegalArgumentException("开店宝不支持解析字段[" + field + "]");
		}
	}
}
