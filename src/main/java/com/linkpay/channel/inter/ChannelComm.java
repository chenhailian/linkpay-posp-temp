package com.linkpay.channel.inter;

import org.jpos.iso.ISOMsg;
import org.jpos.transaction.Context;

import com.linkpay.bank.bean.BankChannelBean;
import com.linkpay.bank.bean.BankMerchBean;

import com.alibaba.fastjson.JSONObject;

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
	 * 进行主密钥下载
	 *
	 * @param context
	 * @param merch
	 *            渠道商户信息
	 * @param refno
	 *            交易参考号
	 * @return
	 * @throws Exception
	 */
	public JSONObject downKey(Context context, BankMerchBean merch, String refno) throws Exception;

	/**
	 * 进行签到
	 *
	 * @param context
	 * @param merch
	 *            渠道商户信息
	 * @param refno
	 *            交易参考号
	 * @return
	 * @throws Exception
	 */
	public JSONObject signIn(Context context, BankMerchBean merch, String refno) throws Exception;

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
