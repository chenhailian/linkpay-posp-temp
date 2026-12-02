package com.linkpay.channel.inter;

import org.jpos.iso.ISOMsg;
import org.jpos.transaction.Context;

import com.linkpay.channel.abs.ResponseEntity;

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
	 * @param context
	 * @return
	 */
	public ISOMsg execute(Context context) throws Exception;

	/**
	 * 解析渠道响应的结果
	 *
	 * @param response 渠道的响应信息
	 * @return
	 * @throws Exception
	 */
	public ResponseEntity parseResponse(ISOMsg response) throws Exception;

}
