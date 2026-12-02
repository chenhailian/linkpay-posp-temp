package com.linkpay.actor.response;

import java.util.HashMap;
import java.util.Map;

import com.linkpay.trans.TransStatusEnum;
import org.jpos.iso.ISOMsg;
import org.jpos.transaction.Context;

import com.linkpay.actor.ResponseActor;
import com.linkpay.bank.bean.BankTransBean;
import com.linkpay.channel.abs.ResponseEntity;
import com.linkpay.channel.response.QrcodeEntity;
import com.linkpay.framework.util.I18nUtil;
import com.linkpay.framework.util.StrUtil;
import com.linkpay.util.ContextUtil;

/**
 * 聚合支付查询
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-3 下午10:13:05
 */
public class QrcodeQueryResponse extends ResponseActor {

	@Override
	protected boolean enableMac() throws Exception {
		return true;
	}

	/**
	 * 更新交易状态
	 */
	@Override
	protected void processTransStatus(Context context, BankTransBean trans, ISOMsg response, ResponseEntity entity) {
		Map<String, Object> param = new HashMap<String, Object>();
		QrcodeEntity qrcodeEntity = (QrcodeEntity) entity;
		BankTransBean orial = ContextUtil.getOrialTrans(context);
		try {
			param.put("id", orial.getId());
			param.put("status", qrcodeEntity.getStatus());
			param.put("authno", qrcodeEntity.getAuthno());
			param.put("settleDate", qrcodeEntity.getSettleDate());
			param.put("orderno", qrcodeEntity.getOrderno());
			param.put("ticketUrl", qrcodeEntity.getUrl());

			/** 设置交易状态和状态说明 **/
			if (qrcodeEntity.getStatus() == TransStatusEnum.PENDING.getCode()) {
				param.put("respCode", "00");
				param.put("respMsg", "PENDING");
			} else if (qrcodeEntity.getStatus() == TransStatusEnum.SUCCESS.getCode()) {
				param.put("respCode", "00");
				param.put("respMsg", "SUCCESS");
			} else if (qrcodeEntity.getStatus() == TransStatusEnum.FAIL.getCode()) {
				param.put("respCode", qrcodeEntity.getRespCode());
				param.put("respMsg", qrcodeEntity.getMessage());
			} else {
				throw new Exception(I18nUtil.getMessage("response.unknown.status"));
			}
			transService.updateStatus(param);
		} catch (Exception e) {
			logger.error("Update trans status error", e);
		}
	}

	@Override
	protected void processMessage(Context context, ISOMsg response, ResponseEntity entity) throws Exception {
		Map<String, String> param = ContextUtil.getPosField51(context);
		QrcodeEntity qrcodeEntity = (QrcodeEntity) entity;
		if (qrcodeEntity.getStatus() == 1 || qrcodeEntity.getStatus() == 2) {
			if (!StrUtil.isEmpty(qrcodeEntity.getOrderno())) {
				param.put("DF03", qrcodeEntity.getOrderno());// 交易订单号
			}
			if (!StrUtil.isEmpty(qrcodeEntity.getUrl())) {
				param.put("DF04", qrcodeEntity.getUrl());// 电子签购单
			}
		}
		response.set(51, posHandler.buildField51(param));

		/** 设置打印信息 **/
		BankTransBean trans = ContextUtil.getOrialTrans(context);
		StringBuffer sb = new StringBuffer();
		sb.append(trans.getChannelMerchno());
		sb.append(trans.getChannelTermno());
		sb.append(trans.getChannelBatchno());
		sb.append(trans.getChannelTraceno());
		response.set(20, sb.toString().getBytes());// 15位商户号+8位终端号+6位凭证号+6位流水号

	}

}
