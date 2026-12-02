package com.linkpay.actor.response;

import com.linkpay.actor.ResponseActor;
import com.linkpay.bank.bean.BankTransBean;
import com.linkpay.channel.abs.ResponseEntity;
import com.linkpay.channel.response.VoidResponseEntity;
import com.linkpay.framework.util.I18nUtil;
import com.linkpay.trans.TransStatusEnum;
import com.linkpay.util.ContextUtil;
import com.linkpay.util.DateUtils;
import org.jpos.iso.ISOMsg;
import org.jpos.transaction.Context;

import java.util.HashMap;
import java.util.Map;

/**
 * 消费撤销的响应处理器
 *
 * @project linkpay-posp
 * @author Richard CHAN
 * @date 2026-04-09
 */
public class RefundResponse extends ResponseActor {

	@Override
	protected boolean enableMac() throws Exception {
		return true;
	}

	@Override
	protected void processMessage(Context context, ISOMsg response, ResponseEntity entity) throws Exception {
		// 撤销交易不需要特殊的报文处理
	}

	/**
	 * 更新交易状态
	 */
	@Override
	protected void processTransStatus(Context context, BankTransBean trans, ISOMsg response, ResponseEntity entity) {
		Map<String, Object> param = new HashMap<String, Object>();
		try {
			String channelDate = DateUtils.mmddToYyyyMmDd(((VoidResponseEntity) entity).getHostDate());
			String channelTime = DateUtils.hhmmssToHhMmSs(((VoidResponseEntity) entity).getHostTime());
			param.put("id", trans.getId());
			param.put("respCode", entity.getRespCode());

			boolean transOK = "00".equals(entity.getRespCode());
			if (transOK) {
				param.put("status", TransStatusEnum.SUCCESS.getCode());
				param.put("respMsg", I18nUtil.getMessage(entity.getMessage()));

				// 如果是VoidResponseEntity，保存渠道返回的额外信息
				if (entity instanceof VoidResponseEntity) {
					VoidResponseEntity voidEntity = (VoidResponseEntity) entity;
					param.put("channelMerchno", voidEntity.getMid());
					param.put("channelTermno", voidEntity.getTid());
					param.put("channelBatchno", voidEntity.getBatchNo());
					param.put("channelTraceno", voidEntity.getInvoiceNo());
					param.put("channelRefno", voidEntity.getRefNo());
					param.put("orderno", voidEntity.getOrderNo());
					param.put("channelTransDate", channelDate);
					param.put("channelTransTime", channelTime);
					param.put("authno", voidEntity.getAuthNo());
					param.put("settleDate", channelDate);
					param.put("cardType", voidEntity.getCardType());
				}

				// 更新原交易状态为已撤销
				BankTransBean orialTrans = ContextUtil.getOrialTrans(context);
				if (orialTrans != null) {
					Map<String, Object> orialParam = new HashMap<String, Object>();
					orialParam.put("id", orialTrans.getId());
					orialParam.put("status", TransStatusEnum.REFUNDED.getCode());
					orialParam.put("respCode", "00");
					orialParam.put("respMsg", I18nUtil.getMessage("txn.type.voided"));
					transService.updateStatus(orialParam);
				}
			} else {
				param.put("status", TransStatusEnum.FAIL.getCode());
				param.put("respMsg", I18nUtil.getMessage(entity.getMessage()));
			}
			transService.updateStatus(param);

			// 交易同步（在业务逻辑执行完成后）
			syncTransRecord(context, trans, entity);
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
