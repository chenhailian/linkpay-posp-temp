package com.linkpay.gateway.codec;

import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOPackager;

import com.linkpay.gateway.message.Iso8583Message;
import com.linkpay.gateway.message.Message;

/**
 * ISO8583 报文编解码器（{@link MessageCodec} 的第一个实现）。
 *
 * <p>
 * 基于 jpos 的 {@link ISOPackager}（通常是 {@code GenericPackager}）实现
 * {@link Message} ↔ 字节序列 的双向转换，作为协议中立序列化的基础设施。
 * 使 {@code macValid}/{@code setMacValue} 等逻辑摆脱对 {@code ISOMsg.pack()} 的直接依赖，
 * 改走统一的 {@link MessageCodec#encode}。
 * </p>
 *
 * <p>
 * 未来 JSON/XML 渠道各自提供对应 Codec 实现，领域逻辑仅依赖 {@link Message} 与 {@link MessageCodec}。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public class Iso8583Codec implements MessageCodec {

	/** jpos 报文解析器 */
	private final ISOPackager packager;

	public Iso8583Codec(ISOPackager packager) {
		if (packager == null) {
			throw new IllegalArgumentException("packager 不能为空");
		}
		this.packager = packager;
	}

	@Override
	public byte[] encode(Message message) throws Exception {
		ISOMsg iso = toIsoMsg(message);
		iso.setPackager(packager);
		return iso.pack();
	}

	@Override
	public Message decode(byte[] data) throws Exception {
		ISOMsg iso = new ISOMsg();
		iso.setPackager(packager);
		iso.unpack(data);
		return new Iso8583Message(iso);
	}

	/**
	 * 将协议中立报文还原为底层 jpos 报文。
	 */
	private ISOMsg toIsoMsg(Message message) {
		if (message instanceof Iso8583Message) {
			return ((Iso8583Message) message).unwrap();
		}
		throw new IllegalArgumentException("期望 Iso8583Message，实际为 " + message.getClass().getName());
	}
}
