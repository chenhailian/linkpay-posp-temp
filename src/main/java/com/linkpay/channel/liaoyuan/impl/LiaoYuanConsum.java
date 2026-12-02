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
import com.linkpay.channel.response.SaleResponseEntity;
import com.linkpay.context.TxnContext;
import com.linkpay.framework.util.StrUtil;
import com.linkpay.gateway.key.KeyState;
import com.linkpay.gateway.message.Message;
import com.linkpay.term.bean.TermInfoBean;

/**
 * 刷卡消费
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-9 下午5:06:53
 */
public class LiaoYuanConsum extends AbstractLiaoYuan {

	@Override
	protected void buildByContext(Context context, KeyState sign, Message request, BankMerchBean merch, TermInfoBean term) throws Exception {
		BankTransBean trans = TxnContext.of(context).trans();
		ISOMsg pos = TxnContext.of(context).request();
		request.setMti("0200");
		if (pos.hasField(2)) {
			request.setField(2, pos.getString(2));
		}
		request.setField(3, "000000");
		request.setField(4, pos.getString(4));
		request.setField(11, sign.getTraceno());
		if (pos.hasField(14)) {
			request.setField(14, pos.getString(14));
		}
		if (pos.hasField(22)) {
			request.setField(22, pos.getString(22));
		}
		if (pos.hasField(23)) {
			request.setField(23, pos.getString(23));
		}
		request.setField(25, "00");
		request.setField(26, "12");

		byte[] tek = ISOUtil.hex2byte(sign.getTek());
		traceEncrypt(pos, request, term, tek, 35);
		traceEncrypt(pos, request, term, tek, 36);

		request.setField(41, merch.getChannelTermno());
		request.setField(42, merch.getChannelMerchno());
		if (pos.hasField(46)) {
			request.setField(46, pos.getString(46));
		}
		request.setField(49, "156");
		if (pos.hasField(51)) {
			request.setField(51, pos.getString(51));
		}
		pinBlock(pos, request, term, sign.getTpk());
		request.setField(53, "2610000000000000");
		if (pos.hasField(55)) {
			request.setField(55, pos.getString(55));
		}
		request.setField(60, "22" + sign.getBatchno() + "000601");
		if (!StrUtil.isEmpty(trans.getAddress())) {
			int index = trans.getAddress().indexOf(",");
			if (index == -1) {
				request.setField(62, trans.getAddress().getBytes());
			} else {
				request.setField(62, trans.getAddress().substring(0, index).getBytes());
			}
		}
		setMacValue(request, sign);
	}

	@Override
	public ResponseEntity parseResponse(Message response) throws Exception {
		LiaoYuanHandler liaoYuanHandler = (LiaoYuanHandler) handler;
		SaleResponseEntity entity = new SaleResponseEntity();
		buildResponseEntity(entity, response);
		if ("00".equals(entity.getRespCode())) {
			/**  设置清算日期  **/
			entity.setSettleDate(response.getField(15));
			/**  设置授权号  **/
			entity.setAuthNo(response.getField(38));
			/**  设置参考号  **/
			String field37 = response.getField(37);
			entity.setRefNo(new String(ISOUtil.hex2byte(field37)));
			/**  设置订单号  **/
			String field51 = response.getField(51);
			Map<String, String> channelField51 = liaoYuanHandler.mapFromF51(field51);
			entity.setOrderNo(channelField51.get("DF03"));
			/**  设置电子签购单地址  **/
			entity.setUrl(channelField51.get("DF04"));
		}
		return entity;
	}
}
