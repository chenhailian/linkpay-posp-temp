package com.linkpay.gateway.channel;

/**
 * 渠道通讯协议类型。
 *
 * <p>
 * 用于标记渠道所采用的协议，供编解码与连接器选择对应实现，
 * 取代 {@code AbstractRedirect#isHttpProtocol()} 这类布尔补丁判断。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public enum ChannelProtocol {

	/** ISO8583（如开店宝） */
	ISO8583("8583"),

	/** HTTP + JSON */
	HTTP_JSON("json");

	private final String label;

	ChannelProtocol(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}
}
