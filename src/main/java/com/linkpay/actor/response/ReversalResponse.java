package com.linkpay.actor.response;

import java.util.HashMap;
import java.util.Map;

import com.linkpay.trans.TransStatusEnum;
import org.jpos.iso.ISOMsg;
import org.jpos.transaction.Context;

import com.linkpay.actor.ResponseActor;
import com.linkpay.bank.bean.BankTransBean;
import com.linkpay.channel.abs.ResponseEntity;
import com.linkpay.framework.util.I18nUtil;
import com.linkpay.util.ContextUtil;

/**
 * 冲正交易的响应处理器<br/>
 * 消费冲正和撤销冲正共用此处理器
 *
 * @project linkpay-posp
 * @author Richard CHAN
 * @date 2026-04-09
 */
public class ReversalResponse extends ResponseActor {

	@Override
	protected boolean enableMac() throws Exception {
		return true;
	}

	@Override
	protected void processMessage(Context context, ISOMsg response, ResponseEntity entity) throws Exception {
		// 冲正交易不需要特殊的报文处理
	}

	/**
	 * 更新交易状态
	 */
	@Override
	protected void processTransStatus(Context context, BankTransBean trans, ISOMsg response, ResponseEntity entity) {
		Map<String, Object> param = new HashMap<String, Object>();
		try {
			param.put("id", trans.getId());
			param.put("respCode", entity.getRespCode());

			boolean transOK = "00".equals(entity.getRespCode());
			if (transOK) {
				param.put("status", TransStatusEnum.REVERSED.getCode());
				param.put("respMsg", I18nUtil.getMessage(entity.getMessage()));
			} else {
				param.put("status", TransStatusEnum.FAIL.getCode());
				param.put("respMsg", I18nUtil.getMessage(entity.getMessage()));
			}
			transService.updateStatus(param);
		} catch (Exception e) {
			logger.error("Update transaction status failed", e);
		}
	}

	@Override
	protected void processErrorTransStatus(Context context, BankTransBean trans, String respCode, String respMsg) {
		try {
			Map<String, Object> param = new HashMap<String, Object>();
			param.put("id", trans.getId());
			param.put("status", TransStatusEnum.FAIL.getCode());
			param.put("respCode", respCode);
			param.put("respMsg", respMsg);
			transService.updateStatus(param);
		} catch (Exception e) {
			logger.error("Update transaction status failed", e);
		}
	}
}
