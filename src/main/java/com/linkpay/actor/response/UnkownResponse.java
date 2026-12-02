package com.linkpay.actor.response;

import org.jpos.iso.ISOMsg;
import org.jpos.transaction.Context;

import com.linkpay.actor.ResponseActor;
import com.linkpay.channel.abs.ResponseEntity;
import com.linkpay.context.TxnContext;
import com.linkpay.framework.util.I18nUtil;

/**
 * 未知的交易类型
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-3 下午4:51:27
 */
public class UnkownResponse extends ResponseActor {

	@Override
	protected void processMessage(TxnContext txn, ISOMsg response, ResponseEntity entity) throws Exception {
		String respCode = response.getString(39);
		if ("00".equals(respCode)) {
			response.set(39, "40");
			setRespMsg(response, I18nUtil.getMessage("feature.not.supported"));
		}
	}

}
