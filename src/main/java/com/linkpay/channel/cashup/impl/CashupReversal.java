package com.linkpay.channel.cashup.impl;

import org.jpos.transaction.Context;

import com.alibaba.fastjson2.JSONObject;
import com.linkpay.bank.bean.BankChannelBean;
import com.linkpay.bank.bean.BankMerchBean;
import com.linkpay.bank.bean.BankTransBean;
import com.linkpay.channel.abs.ResponseEntity;
import com.linkpay.channel.cashup.abs.AbstractCashup;
import com.linkpay.channel.response.ReversalResponseEntity;
import com.linkpay.gateway.key.CashupKeyState;
import com.linkpay.gateway.key.KeyState;
import com.linkpay.gateway.message.JsonMessage;
import com.linkpay.gateway.message.Message;
import com.linkpay.term.bean.TermInfoBean;
import com.linkpay.type.Type;

/**
 * cashup 消费冲正（CDCP Reversal）。
 *
 * <p>
 * 冲正原交易，POST 到 {@code /MmCoreCdcpHost/v1/void/reversal}。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public class CashupReversal extends AbstractCashup {

	@Override
	protected Message executeJsonTransaction(Context context, Type type, String refno,
			BankTransBean trans, BankChannelBean channel, BankMerchBean merch,
			TermInfoBean term, KeyState sign) throws Exception {

		CashupKeyState key = (CashupKeyState) sign;

		JSONObject body = new JSONObject();
		body.put("device_timestamp", String.valueOf(System.currentTimeMillis()));
		body.put("invoice_num", trans.getChannelRefno());
		body.put("settlement_session_num", 0);

		JSONObject resp = cashupConnector().post(baseUrl(context) + "/MmCoreCdcpHost/v1/void/reversal", body, key.getToken());
		return new JsonMessage(resp);
	}

	@Override
	public ResponseEntity parseResponse(Message response) throws Exception {
		ReversalResponseEntity entity = new ReversalResponseEntity();
		if (!(response instanceof JsonMessage)) {
			entity.setRespCode("98");
			entity.setMessage("response.timeout");
			return entity;
		}
		JsonMessage json = (JsonMessage) response;
		String respCode = json.getString("response_code");
		if ("0000".equals(respCode) || "0021".equals(respCode) || "00D0".equals(respCode) || "00".equals(respCode)) {
			entity.setRespCode("00");
			entity.setMessage("成功");
		} else {
			entity.setRespCode(respCode);
			entity.setMessage(json.getString("message"));
		}
		entity.setStatus(json.getString("status"));
		entity.setVersion(json.getString("version"));
		return entity;
	}
}
