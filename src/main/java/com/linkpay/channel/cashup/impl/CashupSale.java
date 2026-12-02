package com.linkpay.channel.cashup.impl;

import org.jpos.iso.ISOMsg;
import org.jpos.transaction.Context;

import com.alibaba.fastjson2.JSONObject;
import com.linkpay.bank.bean.BankChannelBean;
import com.linkpay.bank.bean.BankMerchBean;
import com.linkpay.bank.bean.BankTransBean;
import com.linkpay.channel.abs.ResponseEntity;
import com.linkpay.channel.cashup.abs.AbstractCashup;
import com.linkpay.channel.response.SaleResponseEntity;
import com.linkpay.context.TxnContext;
import com.linkpay.gateway.key.CashupKeyState;
import com.linkpay.gateway.key.KeyState;
import com.linkpay.gateway.message.JsonMessage;
import com.linkpay.gateway.message.Message;
import com.linkpay.term.bean.TermInfoBean;
import com.linkpay.type.Type;

/**
 * cashup 刷卡消费（CDCP Sale）。
 *
 * <p>
 * 将 POS 终端已用 DUKPT 加密好的磁道/PIN/金额等数据组装为 cashup 的 JSON 请求，
 * POST 到 {@code /MmCoreCdcpHost/v1/sale/sale_trx}，并解析响应为 {@link SaleResponseEntity}。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public class CashupSale extends AbstractCashup {

	@Override
	protected Message executeJsonTransaction(Context context, Type type, String refno,
			BankTransBean trans, BankChannelBean channel, BankMerchBean merch,
			TermInfoBean term, KeyState sign) throws Exception {

		CashupKeyState key = (CashupKeyState) sign;
		ISOMsg pos = TxnContext.of(context).request();

		JSONObject body = new JSONObject();
		body.put("device_id", merch.getChannelTermno());
		body.put("device_timestamp", String.valueOf(System.currentTimeMillis()));
		body.put("pos_request_type", "1");
		body.put("pos_cloud_pointer", "DRC-CSZ-" + refno);
		body.put("trx_mode", 1);
		body.put("is_refund", false);

		// DUKPT 加密字段：POS 终端上送时已完成加密，此处按字段语义组装
		// 具体 POS 字段 ↔ cashup 字段映射需按接入规范细化
		body.put("base_amount_enc", encryptAmount(pos, key));
		body.put("base_amount_hash", hashAmount(pos, key));
		body.put("amount_ksn_index", "0");

		putTrack(pos, body, key);
		putPin(pos, body, key);

		JSONObject resp = cashupConnector().post(baseUrl(context) + "/MmCoreCdcpHost/v1/sale/sale_trx", body, key.getToken());
		return new JsonMessage(resp);
	}

	@Override
	public ResponseEntity parseResponse(Message response) throws Exception {
		if (!(response instanceof JsonMessage)) {
			return buildError("98", "response.timeout");
		}
		JsonMessage json = (JsonMessage) response;
		String respCode = json.getString("response_code");
		SaleResponseEntity entity = new SaleResponseEntity();
		if ("0020".equals(respCode) || "00".equals(respCode)) {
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
		entity.setHostDate(json.getString("host_date"));
		entity.setHostTime(json.getString("host_time"));
		entity.setSettleDate(json.getString("host_date"));
		entity.setCardNo(json.getString("masked.pan"));
		entity.setCardholderName(json.getString("card_holder_name"));
		return entity;
	}

	/** 组装磁道2加密字段（DUKPT 加密在上送前完成） */
	private void putTrack(ISOMsg pos, JSONObject body, CashupKeyState key) {
		// track_2_enc / track_2_hash / track_2_len / track_ksn_index
		body.put("track_ksn_index", "0");
		if (pos.hasField(35)) {
			body.put("track_2_enc", pos.getString(35));
			body.put("track_2_len", pos.getString(35).length() / 2);
		}
	}

	/** 组装 PIN 加密字段 */
	private void putPin(ISOMsg pos, JSONObject body, CashupKeyState key) {
		body.put("pin_ksn_index", "0");
		if (pos.hasField(52)) {
			body.put("pinblock_enc", pos.getString(52));
		}
	}

	/** 金额加密（DUKPT）—— 具体算法按接入规范细化 */
	private String encryptAmount(ISOMsg pos, CashupKeyState key) {
		return pos.hasField(4) ? pos.getString(4) : "";
	}

	private String hashAmount(ISOMsg pos, CashupKeyState key) {
		return "";
	}

	private SaleResponseEntity buildError(String code, String msgKey) {
		SaleResponseEntity entity = new SaleResponseEntity();
		entity.setRespCode(code);
		entity.setMessage(msgKey);
		return entity;
	}
}
