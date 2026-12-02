package com.linkpay.actor.response;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import com.linkpay.framework.util.Config;
import com.linkpay.framework.util.I18nUtil;
import com.linkpay.merchpool.frequency.MerchFrequencyManager;
import com.linkpay.merchpool.frequency.MerchFrequencyManagerFactory;
import com.linkpay.trans.MerchModeEnum;
import com.linkpay.trans.TransStatusEnum;
import com.linkpay.trans.ServiceFeeStatusEnum;
import com.linkpay.util.DateUtils;
import org.jpos.iso.ISOMsg;
import org.jpos.transaction.Context;

import com.linkpay.actor.ResponseActor;
import com.linkpay.bank.bean.BankTransBean;
import com.linkpay.channel.abs.ResponseEntity;
import com.linkpay.channel.response.SaleResponseEntity;
import com.linkpay.term.bean.TermInfoBean;
import com.linkpay.util.ContextUtil;

/**
 * 刷卡消费
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-3 下午4:54:52
 */
public class SaleResponse extends ResponseActor {

	/**
	 * 交易是否成功的标志
	 * 用于在 processFinally 中判断是否需要回滚频率控制记录
	 */
	private boolean transSuccess = false;

	@Override
	protected boolean enableMac() throws Exception {
		return true;
	}

	@Override
	protected void processMessage(Context context, ISOMsg response, ResponseEntity entity) throws Exception {
	}

	@Override
	protected void processFinally(Context context) {
		try {
			// 更新商户池日累计金额和月累计金额
			if (Config.chkIfMerchPoolEnable() && (ContextUtil.getRealMerchMode(context) == MerchModeEnum.L1_MERCH.getCode())) {
				String deviceId = ContextUtil.getDeviceId(context);
				if(deviceId == null || deviceId.isEmpty()){
					logger.info("DeviceId is null or empty, skip update hit end time");
					return;
				}
				merchPoolService.updateLastHitTime(deviceId);

				// 频率控制处理
				if (Config.isMerchPoolFrequencyControlEnabled()) {
					try {
						MerchFrequencyManager frequencyManager = MerchFrequencyManagerFactory.getInstance();
						long updateTimeMillis = System.currentTimeMillis();

						if (transSuccess) {
							// 交易成功：正常释放商户
							frequencyManager.releaseMerchant(deviceId, updateTimeMillis);
						} else {
							// 交易失败：回滚使用记录（保守方案）
							// 业务意图：失败交易不应影响权重计算，但最小间隔时间锁定仍然保留
							// 这样既保证了公平性（商户不被误伤），又保留了风控能力（防止恶意刷单）
							frequencyManager.rollbackMerchantUsage(deviceId, updateTimeMillis);
							logger.info("商户[" + deviceId + "]交易失败，已回滚使用记录（不影响权重）");
						}
					} catch (Exception ex) {
						logger.warn("频率控制处理失败，deviceId=" + deviceId, ex);
					}
				}
			}
		} catch (Exception e) {
			logger.error("Update Hit End Time failed", e);
		}
	}

	/**
	 * 更新交易状态
	 */
	@Override
	protected void processTransStatus(Context context, BankTransBean trans, ISOMsg response, ResponseEntity entity) {
		Date date = ContextUtil.getRequestDate(context);
		TermInfoBean term = ContextUtil.getPlatformTerm(context);
		Map<String, Object> param = new HashMap<String, Object>();
		boolean transOK = false;
		SaleResponseEntity saleResponseEntity = (SaleResponseEntity) entity;
		try {


//			param.put("deviceId", ContextUtil.getDeviceId(context));
//			param.put("username", ContextUtil.getUsername(context));
//			param.put("password", ContextUtil.getPassword(context));

			transOK = "00".equals(saleResponseEntity.getRespCode());
			transSuccess = transOK;  // 记录交易状态，供 processFinally 使用
			if (transOK) {
				String channelDate = DateUtils.mmddToYyyyMmDd(saleResponseEntity.getHostDate());
				String channelTime = DateUtils.hhmmssToHhMmSs(saleResponseEntity.getHostTime());
				param.put("id", trans.getId());
				param.put("respCode", entity.getRespCode());
				param.put("authno", saleResponseEntity.getAuthNo());
				param.put("settleDate", channelDate);
//			param.put("ticketUrl", saleResponseEntity.getUrl());
				param.put("channelMerchno", saleResponseEntity.getMid());
				param.put("channelTermno", saleResponseEntity.getTid());
				param.put("channelBatchno", saleResponseEntity.getBatchNo());
				param.put("channelTraceno", saleResponseEntity.getInvoiceNo());
				param.put("channelRefno", saleResponseEntity.getRefNo());
				param.put("orderno", saleResponseEntity.getOrderNo());
				param.put("batchNo", saleResponseEntity.getBatchNo());
				param.put("invoiceNo", saleResponseEntity.getInvoiceNo());

				param.put("channelTransDate", channelDate);
				param.put("channelTransTime", channelTime);
				param.put("cardType", saleResponseEntity.getCardType());

				param.put("status", TransStatusEnum.SUCCESS.getCode());
				param.put("respMsg", I18nUtil.getMessage(saleResponseEntity.getMessage()));
			} else {
				param.put("status", TransStatusEnum.FAIL.getCode());
				param.put("respMsg", I18nUtil.getMessage(saleResponseEntity.getMessage()));
			}
			transService.updateStatus(param);

			// 更新商户池日累计金额和月累计金额
			if(transOK && Config.chkIfMerchPoolEnable() && (ContextUtil.getRealMerchMode(context) == MerchModeEnum.L1_MERCH.getCode())) {
				merchPoolService.updateDailyAndMonthlyAmount(ContextUtil.getDeviceId(context), trans.getTransDate(), trans.getAmount());
			}

			/** 判断是否需要更新服务费状态 **/
			if(Config.chkIfServiceFeeEnable()){
				if (transOK && term.getFeeStatus() == ServiceFeeStatusEnum.PENDING.getCode()
						&& term.getFee().compareTo(trans.getAmount()) == 0) {
					termService.updateFee(term.getId(), ServiceFeeStatusEnum.PAID.getCode(), I18nUtil.getMessage("fee.referno") + trans.getRefno() + "," + I18nUtil.getMessage("fee.datetime") + FULL_FORMAT.format(date));
				}
			}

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
