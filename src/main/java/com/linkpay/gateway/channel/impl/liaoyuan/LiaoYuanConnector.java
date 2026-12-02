package com.linkpay.gateway.channel.impl.liaoyuan;

import org.jpos.transaction.Context;

import com.linkpay.bank.bean.BankChannelBean;
import com.linkpay.channel.liaoyuan.LiaoYuanComm;
import com.linkpay.gateway.channel.ChannelConnector;
import com.linkpay.gateway.message.Iso8583Message;
import com.linkpay.gateway.message.Message;

/**
 * 燎原渠道的通讯连接器（SPI 实现）。
 *
 * <p>
 * 将燎原的「通讯」职责从 {@code LiaoYuanComm} 中剥离出来，实现 {@link ChannelConnector}。
 * 内部委托 {@code LiaoYuanComm} 的收发逻辑（jpos NACChannel + Space），
 * 对外统一操作协议中立的 {@link Message}。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public class LiaoYuanConnector implements ChannelConnector {

	/** 委托的存量通讯实现 */
	private final LiaoYuanComm comm = new LiaoYuanComm();

	@Override
	public Message send(Context context, Message request, BankChannelBean channel, String key) throws Exception {
		org.jpos.iso.ISOMsg isoReq = toIsoMsg(request);
		org.jpos.iso.ISOMsg isoResp = comm.receiveBySend(context, isoReq, channel, key);
		if (isoResp == null) {
			return null;
		}
		return new Iso8583Message(isoResp);
	}

	/**
	 * 发送 8583 报文并同步接收响应（通用原语）。
	 *
	 * <p>密钥管理与交易转发均调用本方法，从而把「密钥逻辑」「交易逻辑」与「通讯」解耦。</p>
	 *
	 * @param context 交易上下文
	 * @param request 已构造好的 8583 请求报文
	 * @param channel 渠道信息
	 * @param headField2 报文头第 2 域信息
	 * @return 响应报文，超时返回 null
	 * @throws Exception 通讯失败
	 */
	public org.jpos.iso.ISOMsg send8583(Context context, org.jpos.iso.ISOMsg request,
			BankChannelBean channel, String headField2) throws Exception {
		return comm.receiveBySend(context, request, channel, headField2);
	}

	/**
	 * 将协议中立报文还原为底层 jpos 报文。
	 */
	private org.jpos.iso.ISOMsg toIsoMsg(Message message) {
		if (message instanceof Iso8583Message) {
			return ((Iso8583Message) message).unwrap();
		}
		throw new IllegalArgumentException("燎原期望 Iso8583Message，实际为 " + message.getClass().getName());
	}
}
