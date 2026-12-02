package com.linkpay.channel.channel.kaidianbao.impl;

import java.util.HashMap;
import java.util.Map;

import org.jpos.iso.ISOMsg;
import org.jpos.transaction.Context;

import com.linkpay.bank.bean.BankMerchBean;
import com.linkpay.bank.bean.BankTransBean;
import com.linkpay.channel.abs.ResponseEntity;
import com.linkpay.channel.channel.kaidianbao.KaiDianBaoHandler;
import com.linkpay.channel.channel.kaidianbao.abs.AbstractKaiDianBao;
import com.linkpay.channel.response.EleSignEntity;
import com.linkpay.context.TxnContext;
import com.linkpay.framework.util.StrUtil;
import com.linkpay.gateway.key.KeyState;
import com.linkpay.gateway.message.Message;
import com.linkpay.term.bean.TermInfoBean;

import com.alibaba.fastjson2.JSONObject;
/**
 * 电子签名(与燎原相比，少了51域)
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-5 上午12:46:39
 */
public class KaiDianBaoEleSign extends AbstractKaiDianBao {

	@Override
	protected void buildByContext(Context context, KeyState sign, Message request, BankMerchBean merch, TermInfoBean term) throws Exception {
		TxnContext txn = TxnContext.of(context);
		ISOMsg pos = txn.request();
		BankTransBean trans = txn.orialTrans();
		KaiDianBaoHandler kaiDianBaoHandler = (KaiDianBaoHandler) handler;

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

		if (pos.hasField(55)) {
			request.setField(55, pos.getString(55));
		}
		request.setField(60, "07" + trans.getChannelBatchno());// 07+批次号

		/**  设置开店宝的定位信息  **/
		if(!StrUtil.isEmpty(trans.getAddress())){
			int index = trans.getAddress().indexOf(",");
			Map<String, String> channelField62 = new HashMap<String, String>();
			if(index == -1){
				channelField62.put("FF02", trans.getAddress());
			}else{
				channelField62.put("FF02", trans.getAddress().substring(0, index));
			}
			request.setField(62, kaiDianBaoHandler.buildField62(channelField62));
		}
		setMacValue(request, sign);
	}

	@Override
	public ResponseEntity parseResponse(ISOMsg response) throws Exception {
		EleSignEntity entity = new EleSignEntity();
		buildResponseEntity(entity, response);
		if("00".equals(entity.getRespCode())){
			entity.setUrl(null);
		}
		return entity;
	}
}
