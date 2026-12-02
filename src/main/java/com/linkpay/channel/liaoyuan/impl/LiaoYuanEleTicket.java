package com.linkpay.channel.liaoyuan.impl;

import java.util.HashMap;
import java.util.Map;

import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOUtil;
import org.jpos.transaction.Context;

import com.linkpay.bank.bean.BankMerchBean;
import com.linkpay.bank.bean.BankTransBean;
import com.linkpay.channel.abs.ResponseEntity;
import com.linkpay.channel.liaoyuan.LiaoYuanHandler;
import com.linkpay.channel.liaoyuan.abs.AbstractLiaoYuan;
import com.linkpay.channel.response.EleTicketEntity;
import com.linkpay.framework.util.StrUtil;
import com.linkpay.term.bean.TermInfoBean;
import com.linkpay.gateway.key.KeyState;

import com.linkpay.gateway.message.Message;

import com.linkpay.context.TxnContext;



/**
 * 电子小票
 * 
 * @project pay-pos-qf
 * @author 李安国
 * @date 2024-9-5 上午12:47:39
 */
public class LiaoYuanEleTicket extends AbstractLiaoYuan {

	@Override
	protected void buildByContext(Context context, KeyState sign, Message request, BankMerchBean merch, TermInfoBean term) throws Exception {
		LiaoYuanHandler liaoYuanHandler = (LiaoYuanHandler) handler;
		BankTransBean trans = TxnContext.of(context).orialTrans();
		Map<String, String> posField51 = TxnContext.of(context).posField51();

		request.setMti("0900");
		request.setField(37, trans.getChannelRefno().getBytes());
		request.setField(41, merch.getChannelTermno());

		/** 设置电子小票的订单信息 **/
		Map<String, String> channelField51 = new HashMap<String, String>();
		channelField51.put("DF01", posField51.get("DF01"));// 设备SN
		channelField51.put("DF02", posField51.get("DF02"));// TUSN
		if (StrUtil.isEmpty(trans.getOrderno())) {
			logger.warn("未找到原交易的订单号，改用原交易的流水号替代");
			channelField51.put("DF03", trans.getChannelBatchno() + trans.getChannelTraceno());
		} else {
			channelField51.put("DF03", trans.getOrderno());// 订单号
		}
		channelField51.put("DF06", "1");// 请求标识(签到下发,其他报文请求带上送签到下发的参数)
		request.setField(51, liaoYuanHandler.buildField51(channelField51));

		/** 设置原交易信息 **/
		request.setField(61, trans.getChannelBatchno() + trans.getChannelTraceno());
	}

	@Override
	public ResponseEntity parseResponse(Message response) throws Exception {
		EleTicketEntity entity = new EleTicketEntity();
		buildResponseEntity(entity, response);
		if("00".equals(entity.getRespCode())){
			String field46 = response.getField(46);
			entity.setUrl(new String(ISOUtil.hex2byte(field46), "GBK"));
		}
		return entity;
	}
}
