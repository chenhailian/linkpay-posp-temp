package com.linkpay.actor.valid;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.jpos.iso.ISOMsg;
import org.jpos.transaction.Context;

import com.linkpay.actor.AbstractActor;
import com.linkpay.context.TxnContext;
import com.linkpay.framework.util.I18nUtil;
import com.linkpay.type.Type;
import com.linkpay.type.TxnFieldSpec;

/**
 * 字段完整性检查
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-3 下午1:42:32
 */
public class FieldActor extends AbstractActor {

	@Override
	public int prepare(long id, Serializable serializable) {
		Context context = (Context) serializable;
		TxnContext txn = TxnContext.of(context);
		Type type = txn.posMsgType();
		ISOMsg request = txn.request();
		try {

			/** 进行字段校验 **/
			logger.info("Checking Field");
			int[] field = TxnFieldSpec.requiredFields(type.getTxnType());
			logger.debug("Mandatory Field " + Arrays.toString(field));
			List<Integer> lack = new ArrayList<Integer>();
			for (int index : field) {
				if (!request.hasField(index)) {
					lack.add(index);
				}
			}

			/** 打印验证结果 **/
			if (lack.size() == 0) {
				logger.info("Check All Fields Successful");
				return PREPARED | NO_JOIN;
			} else {
				txn.respInfo(cfg.get("error-code"), I18nUtil.getMessage("field.required.missing"));
				logger.error("Lack Fields" + lack);
				return ABORTED | NO_JOIN;
			}
		} catch (Exception e) {
			txn.respInfo(cfg.get("error-code"), I18nUtil.getMessage("field.validation.failed"));
			logger.error("Checking All Field Failed", e);
			return ABORTED | NO_JOIN;
		}
	}

}
