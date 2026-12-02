package com.linkpay.channel.inter;

import org.jpos.transaction.Context;

import com.linkpay.channel.abs.ResponseEntity;
import com.linkpay.gateway.message.Message;

/**
 * 转发给渠道
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-4 上午10:37:50
 */
public interface ChannelRedirect {

	/**
	 * 转发给渠道，并接收响应
	 *
	 * @param context 交易上下文
	 * @return 渠道的协议中立响应报文
	 * @throws Exception 转发失败
	 */
	public Message execute(Context context) throws Exception;

	/**
	 * 解析渠道响应的结果
	 *
	 * @param response 渠道的协议中立响应报文
	 * @return 解析后的响应实体
	 * @throws Exception 解析失败
	 */
	public ResponseEntity parseResponse(Message response) throws Exception;

}
