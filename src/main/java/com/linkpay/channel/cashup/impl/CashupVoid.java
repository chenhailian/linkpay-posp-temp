package com.linkpay.channel.cashup.impl;

import org.jpos.transaction.Context;

import com.alibaba.fastjson2.JSONObject;
import com.linkpay.bank.bean.BankChannelBean;
import com.linkpay.bank.bean.BankMerchBean;
import com.linkpay.bank.bean.BankTransBean;
import com.linkpay.channel.abs.ResponseEntity;
import com.linkpay.channel.cashup.abs.AbstractCashup;
import com.linkpay.channel.response.VoidResponseEntity;
import com.linkpay.context.TxnContext;
import com.linkpay.gateway.key.CashupKeyState;
import com.linkpay.gateway.key.KeyState;
import com.linkpay.gateway.message.JsonMessage;
import com.linkpay.gateway.message.Message;
import com.linkpay.term.bean.TermInfoBean;
import com.linkpay.type.Type;

/**
 * cashup 消费撤销（CDCP Void）。
 *
 * <p>
 * 按原交易的发票号（invoice_num）与结算会话号（settlement_session_num）发起撤销，
 * POST 到 {@code /MmCoreCdcpHost/v1/void/void_trx}。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public class CashupVoid extends AbstractCashup {

	@Override
	protected Message executeJsonTransaction(Context context, Type type, String refno,
			BankTransBean trans, BankChannelBean channel, BankMerchBean merch,
			TermInfoBean term, KeyState sign) throws Exception {

		CashupKeyState key = (CashupKeyState) sign;

		JSONObject body = new JSONObject();
		body.put("device_timestamp", String.valueOf(System.currentTimeMillis()));
		body.put("invoice_num", trans.getChannelRefno());
		body.put("settlement_session_num", 0);
		body.put("pos_request_type", "1");
		body.put("pos_cloud_pointer", "");

		JSONObject resp = cashupConnector().post(baseUrl(context) + "/MmCoreCdcpHost/v1/void/void_trx", body, key.getToken());
		return new JsonMessage(resp);
	}

	@Override
	public ResponseEntity parseResponse(Message response) throws Exception {
		if (!(response instanceof JsonMessage)) {
			VoidResponseEntity entity = new VoidResponseEntity();
			entity.setRespCode("98");
			entity.setMessage("response.timeout");
			return entity;
		}
		JsonMessage json = (JsonMessage) response;
		String respCode = json.getString("response_code");
		VoidResponseEntity entity = new VoidResponseEntity();
		if ("0031".equals(respCode) || "00".equals(respCode)) {
			entity.setRespCode("00");
			entity.setMessage("成功");
		} else {
			entity.setRespCode(respCode);
			entity.setMessage(json.getString("message"));
			return entity;
		}
		entity.setRefNo(json.getString("rrn"));
		entity.setAuthNo(json.getString("approval_code"));
		entity.setBatchNo(json.getString("batch_num"));
		entity.setInvoiceNo(json.getString("invoice_num"));
		entity.setMid(json.getString("mid"));
		entity.setTid(json.getString("tid"));
		entity.setHostDate(json.getString("void_host_date"));
		entity.setHostTime(json.getString("void_host_time"));
		entity.setSettleDate(json.getString("void_host_date"));
		entity.setCardNo(json.getString("masked.pan"));
		entity.setCardholderName(json.getString("card_holder_name"));
		return entity;
	}
}
