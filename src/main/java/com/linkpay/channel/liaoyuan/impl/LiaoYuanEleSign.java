package com.linkpay.channel.liaoyuan.impl;

import java.util.HashMap;
import java.util.Map;

import org.jpos.iso.ISOMsg;
import org.jpos.transaction.Context;

import com.linkpay.bank.bean.BankMerchBean;
import com.linkpay.bank.bean.BankTransBean;
import com.linkpay.channel.abs.ResponseEntity;
import com.linkpay.channel.liaoyuan.LiaoYuanHandler;
import com.linkpay.channel.liaoyuan.abs.AbstractLiaoYuan;
import com.linkpay.channel.response.EleSignEntity;
import com.linkpay.framework.util.StrUtil;
import com.linkpay.term.bean.TermInfoBean;
import com.linkpay.gateway.key.KeyState;

import com.linkpay.gateway.message.Message;

import com.linkpay.context.TxnContext;


/**
 * 电子签名(与开店宝相比，多了51域)
 * @project pay-pos-qf
 * @author 李安国
 * @date 2024-9-5 上午12:46:53
 */
public class LiaoYuanEleSign extends AbstractLiaoYuan {

	@Override
	protected void buildByContext(Context context, KeyState sign, Message request, BankMerchBean merch, TermInfoBean term) throws Exception {
		LiaoYuanHandler liaoYuanHandler = (LiaoYuanHandler) handler;
		BankTransBean trans = TxnContext.of(context).orialTrans();
		ISOMsg pos = TxnContext.of(context).request();
		Map<String, String> posField51 = TxnContext.of(context).posField51();
		
		/**  构造电子签名报文  **/
		request.setMti("0920");// 消息类型
		if (pos.hasField(2)) {
			request.setField(2, pos.getString(2));
		}
		if (pos.hasField(4)) {
			request.setField(4, pos.getString(4));
		}
		request.setField(11, trans.getChannelTraceno());
		if (pos.hasField(15)) {
			request.setField(15, pos.getString(15));
		}
		request.setField(37, trans.getChannelRefno().getBytes());
		request.setField(41, merch.getChannelTermno());
		request.setField(42, merch.getChannelMerchno());

		Map<String, String> channelField51 = new HashMap<String, String>();
		channelField51.put("DF01", posField51.get("DF01"));
		channelField51.put("DF02", posField51.get("DF02"));
		if(!StrUtil.isEmpty(trans.getOrderno())){
			channelField51.put("DF03", trans.getOrderno());// 订单号
		}
		channelField51.put("DF06", "1");
		request.setField(51, liaoYuanHandler.buildField51(channelField51));//正常请求后，会返回DF04，即签购单地址
		
		if (pos.hasField(55)) {
			request.setField(55, pos.getString(55));
		}
		request.setField(60, "07" + trans.getChannelBatchno());// 07+批次号
		if (pos.hasField(62)) {
			request.setField(62, pos.getString(62));
		}
		setMacValue(request, sign);
	}

	@Override
	public ResponseEntity parseResponse(Message response) throws Exception {
		LiaoYuanHandler liaoYuanHandler = (LiaoYuanHandler) handler;
		EleSignEntity entity = new EleSignEntity();
		buildResponseEntity(entity, response);
		if("00".equals(entity.getRespCode())){
			String field51 = response.getField(51);
			Map<String, String> channelField51 = liaoYuanHandler.mapFromF51(field51);
			entity.setUrl(channelField51.get("DF04"));
		}
		return entity;
	}

}
