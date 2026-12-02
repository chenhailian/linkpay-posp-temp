package com.linkpay.actor.selector;

import java.io.Serializable;

import org.jpos.transaction.Context;
import org.jpos.transaction.GroupSelector;

import com.linkpay.actor.AbstractActor;
import com.linkpay.context.TxnContext;
import com.linkpay.type.Type;

/**
 * 业务选择器
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-3 下午1:45:41
 */
public class TypeSelector extends AbstractActor implements GroupSelector {

	@Override
	public String select(long id, Serializable serializable) {
		Context context = (Context) serializable;
		Type type = TxnContext.of(context).posMsgType();
		String processor = cfg.get(type.getCode());
		logger.info("TypeSelector: " + processor);
		return processor;
	}

}
