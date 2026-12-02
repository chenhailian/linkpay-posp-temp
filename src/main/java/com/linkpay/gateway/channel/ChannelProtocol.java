package com.linkpay.gateway.channel;

/**
 * 渠道通讯协议类型。
 *
 * <p>
 * 用于标记渠道所采用的协议，作为渠道的身份属性之一。
 * 当前仅接入 ISO8583 协议渠道（开店宝、燎原）；后续接入 HTTP/JSON 等多协议渠道时，
 * 在此扩展对应枚举值，并由各渠道 {@code Channel#protocol()} 声明，取代
 * {@code isHttpProtocol()} 这类布尔补丁判断。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public enum ChannelProtocol {

	/** ISO8583（如开店宝、燎原） */
	ISO8583("8583"),

	/** HTTP + JSON（如 cashup/Cashlez） */
	HTTP_JSON("json");

	private final String label;

	ChannelProtocol(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}
}
