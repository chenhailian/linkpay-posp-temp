package com.linkpay.channel.liaoyuan.impl;

import java.util.Map;

import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOUtil;
import org.jpos.transaction.Context;

import com.linkpay.bank.bean.BankMerchBean;
import com.linkpay.bank.bean.BankTransBean;
import com.linkpay.channel.abs.ResponseEntity;
import com.linkpay.channel.liaoyuan.LiaoYuanHandler;
import com.linkpay.channel.liaoyuan.abs.AbstractLiaoYuan;
import com.linkpay.channel.response.QrcodeEntity;
import com.linkpay.term.bean.TermInfoBean;
import com.linkpay.gateway.key.KeyState;

import com.linkpay.gateway.message.Message;

import com.linkpay.context.TxnContext;



/**
 * 聚合支付交易查询
 * 
 * @project pay-pos-qf
 * @author 李安国
 * @date 2024-9-9 下午4:49:27
 */
public class LiaoYuanQrcodeQuery extends AbstractLiaoYuan {

	@Override
	protected void buildByContext(Context context, KeyState sign, Message request, BankMerchBean merch, TermInfoBean term) throws Exception {
		ISOMsg pos = TxnContext.of(context).request();
		BankTransBean trans = TxnContext.of(context).orialTrans();

		request.setMti("0200");
		request.setField(3, "700000");
		request.setField(11, trans.getChannelTraceno());
		request.setField(41, merch.getChannelTermno());
		request.setField(42, merch.getChannelMerchno());
		if (pos.hasField(51)) {
			request.setField(51, pos.getString(51));
		}
		request.setField(60, "01" + trans.getChannelBatchno());// 01+批次号

		/** 设置原交易信息(批次号+流水号+日期) **/
		StringBuffer sb = new StringBuffer();
		sb.append(trans.getChannelBatchno());
		sb.append(trans.getChannelTraceno());
		sb.append(trans.getTransDate().substring(4).replaceAll("-", ""));
		request.setField(61, sb.toString());
		setMacValue(request, sign);
	}

	@Override
	public ResponseEntity parseResponse(Message response) throws Exception {
		LiaoYuanHandler liaoYuanHandler = (LiaoYuanHandler) handler;
		QrcodeEntity entity = new QrcodeEntity();
		buildResponseEntity(entity, response);
		if ("00".equals(entity.getRespCode()) || "D8".equals(entity.getRespCode())) {
			/**  重置响应码和说明  **/
			if("00".equals(entity.getRespCode())){
				entity.setStatus(2);//成功
				entity.setMessage("成功");
			}else if("D8".equals(entity.getRespCode())){
				entity.setStatus(1);//处理中
				entity.setMessage("处理中");
			}
			
			/**  设置清算日期  **/
			entity.setSettleDate(response.getField(15));
			/**  设置授权号  **/
			entity.setAuthno(response.getField(38));
			/**  设置参考号  **/
			String field37 = response.getField(37);
			entity.setRefno(new String(ISOUtil.hex2byte(field37)));
			/**  设置订单号  **/
			String field51 = response.getField(51);
			Map<String, String> channelField51 = liaoYuanHandler.mapFromF51(field51);
			entity.setOrderno(channelField51.get("DF03"));
			/**  设置电子签购单地址  **/
			entity.setUrl(channelField51.get("DF04"));
		}else{
			entity.setStatus(3);//失败
		}
		return entity;
	}
}
