package com.linkpay.channel.inter;

import org.jpos.iso.ISOMsg;
import org.jpos.transaction.Context;

import com.linkpay.bank.bean.BankChannelBean;

import com.alibaba.fastjson2.JSONObject;

/**
 * 渠道通讯的接口
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-4 下午12:39:45
 */
public interface ChannelComm {


	public  boolean chkIfSignIn(JSONObject jsonObject) ;
	public  boolean chkIfDownKey(JSONObject jsonObject);

	/**
	 * 发送交易报文给渠道
	 *
	 * @param request
	 *            发给渠道的报文
	 * @param channel
	 *            渠道信息
	 * @param headField2
	 *            报文头第2域的信息
	 * @return
	 * @throws Exception
	 */
	public ISOMsg receiveBySend(Context context, ISOMsg request, BankChannelBean channel, String headField2) throws Exception;

}
