package com.linkpay.gateway.codec;

import java.nio.charset.StandardCharsets;

import com.alibaba.fastjson2.JSONObject;
import com.linkpay.gateway.message.JsonMessage;
import com.linkpay.gateway.message.Message;

/**
 * HTTP/JSON 报文编解码器（协议适配层实现）。
 *
 * <p>
 * 将 {@link JsonMessage} 与字节序序列互转：{@code encode} 输出 UTF-8 编码的 JSON 字符串，
 * {@code decode} 把 JSON 字符串解析回报文。供 cashup 等 HTTP/JSON 渠道使用。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public class JsonCodec implements MessageCodec {

	@Override
	public byte[] encode(Message message) throws Exception {
		if (!(message instanceof JsonMessage)) {
			throw new IllegalArgumentException("JsonCodec 仅支持 JsonMessage，实际为 " + message.getClass().getName());
		}
		JsonMessage jsonMessage = (JsonMessage) message;
		return jsonMessage.toJSONString().getBytes(StandardCharsets.UTF_8);
	}

	@Override
	public Message decode(byte[] data) throws Exception {
		String json = new String(data, StandardCharsets.UTF_8);
		JSONObject body = JSONObject.parseObject(json);
		return new JsonMessage(body);
	}
}
