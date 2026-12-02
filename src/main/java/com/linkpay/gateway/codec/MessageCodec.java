package com.linkpay.gateway.codec;

import com.linkpay.gateway.message.Message;

/**
 * 报文编解码 SPI（协议适配层核心接口）。
 *
 * <p>
 * 每个协议提供一种实现：
 * <ul>
 * <li>{@code Iso8583Codec}：基于 jpos {@code GenericPackager} 的 8583 编解码；</li>
 * <li>{@code JsonCodec}：HTTP/JSON 渠道，字段号与 JSON 键的映射；</li>
 * <li>未来 XML / Protobuf 等均可实现同一接口。</li>
 * </ul>
 * </p>
 *
 * <p>
 * 约定 {@code encode} 输出字节序列（可直接写入 socket），
 * {@code decode} 从字节序列还原出 {@link Message}。
 * 领域编排层仅依赖 {@link Message}，不感知底层协议。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public interface MessageCodec {

	/**
	 * 将报文编码为字节序列。
	 *
	 * @param message 协议中立报文
	 * @return 编码后的字节序列
	 * @throws Exception 编码失败
	 */
	byte[] encode(Message message) throws Exception;

	/**
	 * 将字节序列解码为报文。
	 *
	 * @param data 字节序列
	 * @return 协议中立报文
	 * @throws Exception 解码失败
	 */
	Message decode(byte[] data) throws Exception;
}
