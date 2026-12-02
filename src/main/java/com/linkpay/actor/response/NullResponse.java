package com.linkpay.actor.response;

import org.jpos.iso.ISOMsg;
import org.jpos.transaction.Context;

import com.linkpay.actor.ResponseActor;
import com.linkpay.channel.abs.ResponseEntity;
import com.linkpay.context.TxnContext;
/**
 * 其它的，通用的响应信息
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-3 下午4:54:52
 */
public class NullResponse extends ResponseActor {

	@Override
	protected void processMessage(TxnContext txn, ISOMsg response, ResponseEntity entity) throws Exception {
	}

}
