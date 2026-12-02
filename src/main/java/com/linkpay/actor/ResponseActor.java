package com.linkpay.actor;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import com.linkpay.merchpool.service.MerchPoolService;
import com.linkpay.trans.ErsHandle;
import com.linkpay.trans.TransHandle;
import com.linkpay.util.KitUtil;
import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOSource;
import org.jpos.iso.ISOUtil;
import org.jpos.transaction.Context;

import com.linkpay.bank.bean.BankOrderBean;
import com.linkpay.bank.bean.BankTransBean;
import com.linkpay.bank.service.BankOrderService;
import com.linkpay.bank.service.BankTransService;
import com.linkpay.channel.abs.ResponseEntity;
import com.linkpay.framework.crypto.Md5;
import com.linkpay.framework.util.I18nUtil;
import com.linkpay.framework.util.Config;
import com.linkpay.framework.util.StrUtil;
import com.linkpay.term.bean.TermInfoBean;
import com.linkpay.term.service.TermInfoService;
import com.linkpay.type.Type;
import com.linkpay.util.ContextUtil;
import com.linkpay.util.MacUtil;

import com.alibaba.fastjson.JSONObject;

/**
 * 最终处理的业务处理器<br/>
 * 不管交易是否成功还是失败，都会调用该类
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-3 下午1:42:32
 */
public abstract class ResponseActor extends AbstractActor {

	/**
	 * 订单信息的业务处理层
	 */
	protected BankOrderService orderService = new BankOrderService(logger);
	/**
	 * 交易信息的业务处理层
	 */
	protected BankTransService transService = new BankTransService(logger);
	/**
	 * 终端信息的业务处理层
	 */
	protected TermInfoService termService = new TermInfoService(logger);

	/**
	 * 商户池金额的更新业务处理层
	 */
	protected MerchPoolService merchPoolService = new MerchPoolService(logger);

	/**
	 * 交易同步器
	 * @return
	 */
	protected TransHandle transHandle = new TransHandle();

	/**
	 * ERS电子签购单同步器
	 */
	protected ErsHandle ersHandle = new ErsHandle();
	@Override
	public int prepare(long id, Serializable context) {
		return prepareForAbort(id, context);
	}

	@Override
	public void abort(long id, Serializable context) {
		prepareForAbort(id, context);
	}

	@Override
	public int prepareForAbort(long id, Serializable serializable) {
		Context context = (Context) serializable;
		Type type = ContextUtil.getPosMsgType(context);
		BankOrderBean order = ContextUtil.getOrder(context);
		ISOSource source = ContextUtil.getSource(context);
		String respCode = ContextUtil.getRespCode(context);
		String respMsg = ContextUtil.getRespMessage(context);
		ResponseEntity entity = ContextUtil.getChannelResponseEntity(context);
		ISOMsg response = null;
		try {
			/** 初始化交易状态和错误说明 **/
//			if (StrUtil.isEmpty(respCode)){
//				respCode = "96";
//				respMsg = I18nUtil.getMessage("response.system.error");
//			} else
			if (StrUtil.isEmpty(respCode) || "00".equals(respCode)) {
				respCode = "00";
				respMsg = I18nUtil.getMessage("response.success");
			} else {
				if (StrUtil.isEmpty(respMsg)) {
					if (entity == null) {
						respMsg = I18nUtil.getMessage("response.fail");
					} else {
						respMsg = entity.getMessage();
					}
				}
			}

			/** 设置订单表的交易状态 **/
			if (order != null) {
				orderService.updateResponse(order.getId(), respCode, respMsg);
			}

			/** 构造响应给POS机的报文 **/
			ISOMsg channel = ContextUtil.getChannelResponseMsg(context);
			response = buildResponse(context, channel, respCode, respMsg);

			try {
				/** 处理响应报文 **/
//				if (!type.isPayment() && !type.isEleSignOrTicket()) {
//					// 电子签名、电子小票、扫码支付、扫码查询、刷卡消费(暂未使用)这5类交易要求entity不能为空
//					processMessage(context, response, entity);
//				} else {
//					if (entity != null) {
//						processMessage(context, response, entity);
//					}
//				}
				processMessage(context, response, entity);
			} catch (Exception e) {
				response.set(39, "06");
				setRespMsg(response, I18nUtil.getMessage("response.system.error"));
				logger.error("处理响应报文失败", e);
			}

			/** 计算MAC **/
			if (enableMac()) {
				generateMac(context, response);
			}

			/** 保存订单响应的报文 **/
			if (order != null) {
				JSONObject obj = JSONObject.parseObject(order.getRemark());
				byte[] respByte = response.pack();
				obj.put("response", ISOUtil.byte2hex(respByte));
				orderService.updateRemark(order.getId(), obj.toString());
				respByte = null;
			}

			/** 更新交易状态 **/
			BankTransBean trans = null;
			if ((type.isPayment())) {
				trans = ContextUtil.getTrans(context);
			}else if( type.isVoid() || type.isReversal() || type.isRefund()){
				trans = ContextUtil.getOrialTrans(context);
			}
			if(trans != null){
				// 扫码支付、扫码查询、刷卡消费这3类交易，要求entity不能为空
				if (entity == null){//渠道无返回交易状态
					processErrorTransStatus(context, trans, respCode, respMsg);
				}else{//渠道有返回交易状态
					processTransStatus(context, trans, response, entity);
				}
				return PREPARED | NO_JOIN;
			}else{
				return ABORTED | NO_JOIN;
			}

		} catch (Exception e) {
			ContextUtil.putRespInfo(context, cfg, I18nUtil.getMessage("response.system.error"));
			logger.error("系统处理异常", e);
			/** 构造异常响应报文，确保终端能收到错误信息 **/
			if (response == null) {
				try {
					ISOMsg request = ContextUtil.getPosRequestMsg(context);
					if (request != null) {
						// 构造最基本的错误响应
						response = new ISOMsg();
						response.setDirection(ISOMsg.OUTGOING);
						response.setHeader(request.getHeader());
						response.setPackager(request.getPackager());
						byte[] data = request.pack();
						response.unpack(data);
						response.setResponseMTI();
						response.set(39, "96"); // 系统异常
						setRespMsg(response, I18nUtil.getMessage("response.system.error"));
						logger.info("已构造异常响应报文");
					}
				} catch (Exception ex) {
					logger.error("构造异常响应报文失败", ex);
				}
			}
			return ABORTED | NO_JOIN;
		} finally {
			/** 响应信息给POS机 **/
			processFinally(context);
			response(source, response);
		}
	}

	/**
	 * 响应给POS机的报文增加额外的属性<br/>
	 * 应用于如下的接口
	 * @see
	 * @param context
	 * @param response
	 *            响应给POS机的报文
	 */
	protected abstract void processMessage(Context context, ISOMsg response, ResponseEntity entity) throws Exception;

	/**
	 * 成功交易后，是否计算MAC
	 *
	 * @return
	 * @throws Exception
	 */
	protected boolean enableMac() throws Exception {
		return false;
	}

	/**
	 * 重新计算MAC
	 *
	 * @param context
	 * @param response
	 * @throws Exception
	 */
	protected void generateMac(Context context, ISOMsg response) throws Exception {
		TermInfoBean term = ContextUtil.getPlatformTerm(context);

		// 检查终端信息是否存在
		if (term == null) {
			logger.warn("终端信息为空，无法计算MAC");
			response.set("39", "ZZ");
			setRespMsg(response, I18nUtil.getMessage("terminal.info.not.exist"));
			return;
		}

		// 检查remark是否为空
		if (StrUtil.isEmpty(term.getRemark())) {
			logger.warn("终端备注信息为空，无法计算MAC");
			response.set("39", "ZZ");
			setRespMsg(response, I18nUtil.getMessage("terminal.download.key.first"));
			return;
		}

		JSONObject remark = null;
		try {
			remark = JSONObject.parseObject(term.getRemark());
		} catch (Exception e) {
			logger.warn("终端备注信息格式错误，无法计算MAC: " + term.getRemark(), e);
			response.set("39", "ZZ");
			setRespMsg(response, I18nUtil.getMessage("terminal.config.error"));
			return;
		}


		/** 判断是否完成了主密钥下载 **/
		if (!remark.containsKey("down")) {
			response.set("39", "ZZ");
			setRespMsg(response, I18nUtil.getMessage("terminal.download.key.first"));
			return;
		}
		JSONObject down = remark.getJSONObject("down");
		if (!"00".equals(down.getString("code")) || StrUtil.isEmpty(down.getString("tmk"))) {
			response.set("39", "ZZ");
			setRespMsg(response, I18nUtil.getMessage("terminal.redownload.key"));
			return;
		}

		/** 判断是否完成了签到 **/
		if (!remark.containsKey("sign")) {
			response.set("39", "ZZ");
			setRespMsg(response, I18nUtil.getMessage("terminal.signin.first"));
			return;
		}
		JSONObject sign = remark.getJSONObject("sign");
		if (!"00".equals(sign.getString("code")) || StrUtil.isEmpty(sign.getString("tak"))) {
			response.set("39", "ZZ");
			setRespMsg(response, I18nUtil.getMessage("terminal.resign.in"));
			return;
		}

		byte[] keyByte = ISOUtil.hex2byte(sign.getString("tak"));
//		logger.info("工作密钥TAK:" + sign.getString("tak"));
		response.set(64, "0000000000000000");
		String hex = ISOUtil.byte2hex(response.pack());
		hex = hex.substring(0, hex.length() - 16);
//		logger.info("签名源数据:" + hex.toUpperCase());
		byte[] src = ISOUtil.hex2byte(hex);
		String result = ISOUtil.byte2hex(MacUtil.ecb(keyByte, src));
//		logger.info("签名结果:" + result);
		response.set(64, result);
	}

	/**
	 * 构造响应信息
	 *
	 * @param context
	 *            上下文信息
	 * @param channel
	 *            渠道响应
	 * @param respCode
	 *            响应码
	 * @param respMsg
	 *            响应信息
	 * @return
	 * @throws Exception
	 */
	protected ISOMsg buildResponse(Context context, ISOMsg channel, String respCode, String respMsg) throws Exception {
		Date date = ContextUtil.getRequestDate(context);
		ISOMsg request = ContextUtil.getPosRequestMsg(context);

		/** 实现报文复制 **/
		ISOMsg response = new ISOMsg();
		response.setDirection(ISOMsg.OUTGOING);
		response.setHeader(request.getHeader());
		response.setPackager(request.getPackager());
		byte[] data = request.pack();
		response.unpack(data);

		/** 去掉报文 **/
		response.setResponseMTI();
		if (!StrUtil.isEmpty(cfg.get("unset"))) {
			int[] unset = ISOUtil.toIntArray(cfg.get("unset"));
			response.unset(unset);
		}

		/** 新增报文 **/
		if (!StrUtil.isEmpty(cfg.get("set"))) {
			int[] set = ISOUtil.toIntArray(cfg.get("set"));
			for (int index : set) {
				if (index == 12) {// 设置时间
					response.set(12, timeFormat.format(date));
				} else if (index == 13) {// 设置日期
					response.set(13, dateFormat.format(date).substring(4));
				}
//				else if (index == 37) {// 设置参考号
//					String refno = context.getString("refno");
//					if (!StrUtil.isEmpty(refno)) {
//						response.set(37, ISOUtil.byte2hex(refno.getBytes()));
//					} else {
//						logger.warn("本地参考号为空，无法返回参考号");
//					}
//				}
				else if (index == 64) {
					// 无需处理
				} else {
					if (channel != null && channel.hasField(index)) {
						response.set(index, channel.getString(index));
					}
				}
			}
		}

		/** 设置响应代码 **/
		response.set(39, respCode);

		/** 设置响应的中文信息 **/
		setRespMsg(response, respMsg);
		return response;
	}

	/**
	 * 更新交易表的状态
	 *
	 * @param context
	 * @param trans
	 * @param response
	 * @param entity
	 */
	protected void processTransStatus(Context context, BankTransBean trans, ISOMsg response, ResponseEntity entity) {
		// 统一处理交易同步
		syncTransRecord(context, trans, entity);
	}

	/**
	 * 统一处理交易记录同步（包含交易同步和ERS同步）
	 *
	 * @param context 交易上下文
	 * @param entity 响应实体
	 */
	protected void syncTransRecord(Context context, BankTransBean trans, ResponseEntity entity) {
		try {
			Type type = ContextUtil.getPosMsgType(context);
			boolean transOK = "00".equals(entity.getRespCode());
			if (transOK) {
				// 交易记录同步到ct_trx  && !Config.chkIfTransactionMockEnable()
				if (TransHandle.chkSyncEnable) {
					try{
						transHandle.sendTransRecord(context, entity, type);
					}catch (Exception e){
						logger.error("Sync trans record failed", e);
					}

				}
				// 交易记录同步到ERS电子签购单系统  && !Config.chkIfTransactionMockEnable()
				if (ErsHandle.chkErsEnable ) {
					try{
						ersHandle.sendErsRecord(context, entity, type);
					}catch (Exception e){
						logger.error("Sync trans to ERS failed", e);
					}
				}

			}
		} catch (Exception e) {
			logger.error("Sync trans record failed", e);
		}
	}

	protected void processErrorTransStatus(Context context, BankTransBean trans, String respCode, String respMsg){

	}

	protected void processFinally(Context context){

	}

	/**
	 * 设置响应的中文信息
	 *
	 * @param response
	 * @param respMsg
	 *            中文信息
	 * @throws Exception
	 */
	protected void setRespMsg(ISOMsg response, String respMsg) throws Exception {
		if (StrUtil.isEmpty(respMsg)) {
			return;
		}
//		logger.info("设置交易的响应码说明 ==> " + respMsg);
		byte[] msgByte = respMsg.getBytes(StandardCharsets.UTF_8);
		response.set(56, msgByte);
	}

	/**
	 * 设置商户名称
	 *
	 * @param response
	 * @param merchName
	 *            商户名称
	 * @throws Exception
	 */
	protected void setMerchName(ISOMsg response, String merchName) throws Exception {
		if (StrUtil.isEmpty(merchName)) {
			return;
		}
		merchName = merchName + "                                        ";
		byte[] msgByte = merchName.getBytes(StandardCharsets.UTF_8);
		byte[] result = new byte[40];
		System.arraycopy(msgByte, 0, result, 0, result.length);
		response.set(43, result);
	}

	/**
	 * 响应信息给POS机
	 *
	 * @param source
	 * @param response
	 */
	protected void response(ISOSource source, ISOMsg response) {
		if (response == null) {
			logger.error("Build response data fail");
			return;
		}
		try {
			source.send(response);
			logger.info("POSP To POS Completed.");
		} catch (Exception e) {
			logger.info("Failed the response to POS", e);
		}
	}

	/**
	 * 加密机身号
	 *
	 * @param serialno
	 *            机身号
	 * @return
	 * @throws Exception
	 */
	protected String encrypt(String serialno) throws Exception {
		StringBuffer s1 = new StringBuffer(serialno);
		StringBuffer s2 = new StringBuffer();
		s2.append(s1.reverse());
		s2.append(serialno);
		String s3 = Md5.encrypt(s2.toString()).toUpperCase();
		StringBuffer s4 = new StringBuffer();
		s4.append(serialno);
		s4.append(s3.substring(0, 3));
		s4.append(s3.substring(s3.length() - 3));
		return s4.toString();
	}
}
