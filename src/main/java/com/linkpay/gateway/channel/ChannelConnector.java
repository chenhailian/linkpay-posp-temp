package com.linkpay.gateway.channel;

import org.jpos.transaction.Context;

import com.linkpay.bank.bean.BankChannelBean;
import com.linkpay.gateway.message.Message;

/**
 * 渠道通讯连接器 SPI。
 *
 * <p>
 * 将原本耦合在 {@code AbstractComm} 中的「通讯」职责剥离为独立可插拔组件，
 * 负责与渠道建立连接、发送报文、接收响应，不涉及密钥与字段映射。
 * </p>
 *
 * <p>
 * 入参出参统一为协议中立的 {@link Message}：8583 渠道内部用 jpos 收发并包装，
 * HTTP/JSON 渠道用 HTTP 客户端收发并包装，均实现同一接口。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public interface ChannelConnector {

	/**
	 * 获取该连接器所服务的渠道标识（AppCode）。
	 *
	 * @return 渠道 AppCode
	 */
	String appCode();

	/**
	 * 建立与渠道的连接（或完成握手准备）。
	 *
	 * @throws Exception 连接失败
	 */
	void connect() throws Exception;

	/**
	 * 发送报文并接收同步响应。
	 *
	 * @param context 交易上下文
	 * @param request 请求报文
	 * @param channel 渠道信息
	 * @param key 报文唯一标识（用于响应匹配，如 8583 报文头第 2 域）
	 * @return 响应报文，超时返回 null
	 * @throws Exception 通讯失败
	 */
	Message send(Context context, Message request, BankChannelBean channel, String key) throws Exception;

	/**
	 * 关闭连接、释放资源。
	 */
	void close();
}
