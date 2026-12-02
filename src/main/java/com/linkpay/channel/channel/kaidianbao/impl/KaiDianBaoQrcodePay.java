package com.linkpay.channel.channel.kaidianbao.impl;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOUtil;
import org.jpos.transaction.Context;

import com.linkpay.bank.bean.BankMerchBean;
import com.linkpay.bank.bean.BankTransBean;
import com.linkpay.channel.abs.ResponseEntity;
import com.linkpay.channel.channel.kaidianbao.KaiDianBaoHandler;
import com.linkpay.channel.channel.kaidianbao.abs.AbstractKaiDianBao;
import com.linkpay.channel.response.QrcodeEntity;
import com.linkpay.context.TxnContext;
import com.linkpay.framework.util.StrUtil;
import com.linkpay.gateway.key.KeyState;
import com.linkpay.gateway.message.Message;
import com.linkpay.term.bean.TermInfoBean;

import com.alibaba.fastjson2.JSONObject;

/**
 * 聚合支付消费
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-9 下午4:51:02
 */
public class KaiDianBaoQrcodePay extends AbstractKaiDianBao {

	@Override
	protected void buildByContext(Context context, KeyState sign, Message request, BankMerchBean merch, TermInfoBean term) throws Exception {
		TxnContext txn = TxnContext.of(context);
		BankTransBean trans = txn.trans();
		ISOMsg pos = txn.request();
		String field22 = pos.getString(22);
		if ("031".equals(field22)) {// 上送支付码,即被扫(B扫C)
			buildSendCode(context, request, pos, sign, merch, trans);
		} else if ("032".equals(field22)) {// 二维码下载,即主扫(C扫 B)
			buildQrcodeDown(context, request, pos, sign, merch, trans);
		}
	}

	/**
	 * 上送支付码
	 *
	 * @param content
	 * @param request
	 * @param pos
	 * @param sign
	 * @param merch
	 * @param trans
	 * @throws Exception
	 */
	private void buildSendCode(Context context, Message request, ISOMsg pos, KeyState sign, BankMerchBean merch, BankTransBean trans) throws Exception {
		KaiDianBaoHandler kaiDianBaoHandler = (KaiDianBaoHandler) handler;
		TxnContext txn = TxnContext.of(context);

		request.setMti("0600");// 消息类型
		request.setField(3, "801001");// 801001-条码支付
		request.setField(4, pos.getString(4));
		request.setField(11, sign.getTraceno());
		Date date = new Date();
		request.setField(12, TIME_FORMAT.format(date));// 交易时间
		request.setField(13, DATE_FORMAT.format(date));// 交易日期
		request.setField(25, "69");// 69-条码支付
		request.setField(41, merch.getChannelTermno());
		request.setField(42, merch.getChannelMerchno());

		Map<String, String> posField51 = txn.posField51();
		String payCode = posField51.get("DF07");// 二维码被扫授权码

		Map<String, String> channelField46 = new HashMap<String, String>();
		channelField46.put("04", "02");// 终端类型
		channelField46.put("05", posField51.get("DF02"));// 终端序列号
		Map<String, String> posField46 = txn.posField46();
		if (posField46.containsKey("04")) {
			channelField46.put("07", posField46.get("04"));// 硬件序列号密文数据
		}
		channelField46.put("06", payCode.substring(payCode.length() - 6));
		channelField46.put("08", "V0.0.5.0");// 应用程序版本号
		request.setField(46, kaiDianBaoHandler.buildField46(channelField46, true));

		Map<String, String> channelField48 = new HashMap<String, String>();
		channelField48.put("C1", "C800000");// C800000-聚合支付,C801000-支付宝支付,C802000-微信支付,C803000-银联二维码支付
		channelField48.put("C2", trans.getRefno());// 客户端请求流水号
		request.setField(48, kaiDianBaoHandler.buildField48(channelField48));

		/** 设置开店宝的定位信息 **/
		if (!StrUtil.isEmpty(trans.getAddress())) {
			int index = trans.getAddress().indexOf(",");
			Map<String, String> channelField62 = new HashMap<String, String>();
			if (index == -1) {
				channelField62.put("FF02", trans.getAddress());
			} else {
				channelField62.put("FF02", trans.getAddress().substring(0, index));
			}
			request.setField(62, kaiDianBaoHandler.buildField62(channelField62));
		}
		setMacValue(request, sign);
	}

	/**
	 * 二维码下载，即扫码支付
	 *
	 * @param content
	 * @param request
	 * @param pos
	 * @param sign
	 * @param merch
	 * @param trans
	 * @throws Exception
	 */
	private void buildQrcodeDown(Context context, Message request, ISOMsg pos, KeyState sign, BankMerchBean merch, BankTransBean trans) throws Exception {
		KaiDianBaoHandler kaiDianBaoHandler = (KaiDianBaoHandler) handler;
		TxnContext txn = TxnContext.of(context);

		request.setMti("0700");// 消息类型
		request.setField(3, "802001");// 802001-扫码支付
		request.setField(4, pos.getString(4));
		request.setField(11, sign.getTraceno());
		Date date = new Date();
		request.setField(12, TIME_FORMAT.format(date));// 交易时间
		request.setField(13, DATE_FORMAT.format(date));// 交易日期
		request.setField(25, "68");// 68-扫码支付
		request.setField(41, merch.getChannelTermno());
		request.setField(42, merch.getChannelMerchno());

		Map<String, String> posField51 = txn.posField51();
		Map<String, String> channelField46 = new HashMap<String, String>();
		channelField46.put("04", "02");// 终端类型
		channelField46.put("05", posField51.get("DF01"));// 终端序列号
		channelField46.put("08", "V0.0.5.0");// 应用程序版本号
		request.setField(46, kaiDianBaoHandler.buildField46(channelField46, true));

		Map<String, String> channelField48 = new HashMap<String, String>();
		channelField48.put("C1", "C802000");// C800000-聚合支付,C801000-支付宝支付,C802000-微信支付,C803000-银联二维码支付
		channelField48.put("C2", trans.getRefno());// 客户端请求流水号
		request.setField(48, kaiDianBaoHandler.buildField48(channelField48));// 例如：C10743383032303030C21A3234303730393137313835373130303435313832303030303137

		/** 设置开店宝的定位信息 **/
		if (!StrUtil.isEmpty(trans.getAddress())) {
			int index = trans.getAddress().indexOf(",");
			Map<String, String> channelField62 = new HashMap<String, String>();
			if (index == -1) {
				channelField62.put("FF02", trans.getAddress());
			} else {
				channelField62.put("FF02", trans.getAddress().substring(0, index));
			}
			request.setField(62, kaiDianBaoHandler.buildField62(channelField62));
		}
		setMacValue(request, sign);
	}


	@Override
	public ResponseEntity parseResponse(ISOMsg response) throws Exception {
		QrcodeEntity entity = new QrcodeEntity();
		buildResponseEntity(entity, response);
		if ("00".equals(entity.getRespCode()) || "D8".equals(entity.getRespCode())) {
			/**  重置响应码和说明  **/
			entity.setStatus(1);//处理中
			entity.setMessage("处理中");

			/**  设置清算日期  **/
			entity.setSettleDate(response.getString(15));
			/**  设置授权号  **/
			entity.setAuthno(response.getString(38));
			/**  设置参考号  **/
			String field37 = response.getString(37);
			entity.setRefno(new String(ISOUtil.hex2byte(field37)));
			/**  设置订单号  **/
			entity.setOrderno(null);
			/**  设置电子签购单地址  **/
			entity.setUrl(null);
		}else{
			entity.setStatus(3);//失败
		}
		return entity;
	}
}
