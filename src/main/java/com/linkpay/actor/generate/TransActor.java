package com.linkpay.actor.generate;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

import com.linkpay.trans.CardTypeEnum;
import com.linkpay.trans.TransStatusEnum;
import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOUtil;
import org.jpos.transaction.Context;

import com.linkpay.actor.AbstractActor;
import com.linkpay.bank.bean.BankTransBean;
import com.linkpay.bank.service.BankTransService;
import com.linkpay.finance.bean.CardBinBean;
import com.linkpay.finance.service.CardBinService;
import com.linkpay.framework.crypto.Des;
import com.linkpay.framework.util.I18nUtil;
import com.linkpay.framework.util.StrUtil;
import com.linkpay.term.bean.TermInfoBean;
import com.linkpay.type.Type;
import com.linkpay.util.ContextUtil;
import com.linkpay.util.LBSUtil;

import com.alibaba.fastjson.JSONObject;

/**
 * 交易入库<br/>
 * 1.创建交易信息<br/>
 * 2.只有刷卡消费和扫码交易才会创建交易信息<br/>
 *
 * @project linkpay-posp
 * @author Richard CHAN
 * @date 2024-9-3 下午1:42:32
 */
public class TransActor extends AbstractActor {

	/**
	 * 卡BIN的业务处理层
	 */
	private CardBinService cardBinService = new CardBinService(logger);
	/**
	 * 交易的的业务处理层
	 */
	private BankTransService transService = new BankTransService(logger);

	@Override
	public int prepare(long id, Serializable serializable) {
		Context context = (Context) serializable;
		Type type = ContextUtil.getPosMsgType(context);
		ISOMsg request = ContextUtil.getPosRequestMsg(context);
		TermInfoBean term = ContextUtil.getPlatformTerm(context);
		Date date = ContextUtil.getRequestDate(context);
		String refno = ContextUtil.getPlatformRefno(context);
		Map<String, String> field51 = ContextUtil.getPosField51(context);
		try {
			/** 创建交易信息 **/
			BankTransBean trans = null;
			if (type.isCardSale()) {// 刷卡消费
				trans = buildCardSaleTrans(request, date, term, field51);
			} else if (type.isQrSale()) {// 扫码消费
				trans = buildQrSaleTrans(request, date, term, field51);
			} else if (type.isCardVoid()) {// 消费撤销
				trans = buildCardVoidTrans(request, date, term, field51);
			} else if (type.isCardVoid()) {// 消费撤销
				trans = buildCardRefundTrans(request, date, term, field51);
			} else if (type.isCardSaleReversal() // 消费冲正
					|| type.isCardVoidReversal()) {// 撤销冲正
				trans = buildReversalTrans(request, date, term, field51, type);
			} else {
				ContextUtil.putRespInfo(context, cfg, I18nUtil.getMessage("transaction.no.need.create"));
				return ABORTED | NO_JOIN;
			}
			/** 保存冲正原因码(39域) **/
			if (type.isReversal() && request.hasField(39)) {
				ContextUtil.putReversalReason(context, request.getString(39));
			}
			trans.setRefno(refno);// 设置参考号
			if(isDoubleTraceno(trans)){
				ContextUtil.putRespInfo(context, "94", I18nUtil.getMessage("serial.number.duplicate"));
				return ABORTED | NO_JOIN;
			}
			int result = transService.insert(trans);
			logger.info("Create Transaction Information[" + result + "]:\r\n" + trans);
			ContextUtil.putTrans(context, trans);
			return PREPARED | NO_JOIN;
		} catch (Exception e) {
			ContextUtil.putRespInfo(context, cfg, I18nUtil.getMessage("transaction.creation.failed"));
			logger.error("Create Transaction Information Fail", e);
			return ABORTED | NO_JOIN;
		}
	}

	/**
	 * 判断POS上送的流水号是否重复
	 *
	 * @param trans
	 * @return
	 */
	private boolean isDoubleTraceno(BankTransBean trans) {
		try {
			String merchno = trans.getMerchno();
			String termno = trans.getTermno();
			String batchno = trans.getBatchno();
			String traceno = trans.getTraceno();
			BankTransBean flag = transService.getByTraceno(merchno, termno, batchno, traceno);
			if (flag == null) {
				logger.info("Trans No:" + traceno + " is Normal, Can Be Used");
				return false;
			} else {
				logger.error("Double Trans No:" + traceno + " is duplicate, Can not be used");
				throw new Exception(I18nUtil.getMessage("serial.number.duplicate"));
			}
		} catch (Exception e) {
			logger.error("Checking Trans No Error:" + e.getMessage());
			return true;
		}
	}

	/**
	 * 构造二维码的交易信息
	 *
	 * @param request
	 *            POS机的请求报文
	 * @param date
	 *            POS机请求的时间
	 * @param term
	 *            平台终端信息
	 * @param field51
	 *            POS上送的51域信息(里面包含POS机的TUSN号)
	 * @return
	 * @throws Exception
	 */
	private BankTransBean buildQrSaleTrans(ISOMsg request, Date date, TermInfoBean term, Map<String, String> field51) throws Exception {
		BankTransBean bean = new BankTransBean();
		bean.setBranchno(term.getBranchno());
		bean.setBranchName(term.getBranchName());
		bean.setAgentno(term.getAgentno());
		bean.setAgentName(term.getAgentName());
		bean.setMerchno(request.getString(42));
		bean.setTermno(request.getString(41));
		bean.setTransDate(DATE_FORMAT.format(date));
		bean.setTransTime(TIME_FORMAT.format(date));
		String field22 = request.getString(22);
		if ("031".equals(field22)) {
			bean.setCodeMemo(I18nUtil.getMessage("txn.type.qrcode.upload"));
		} else if ("032".equals(field22)) {
			bean.setCodeMemo(I18nUtil.getMessage("txn.type.qrcode.download"));
		} else {
			bean.setCodeMemo(I18nUtil.getMessage("txn.type.unknown"));
		}
		bean.setInputType(Integer.parseInt(field22));
		bean.setMerchName(term.getMerchName());
		bean.setStatus(TransStatusEnum.PENDING.getCode());// 交易状态(1-处理中,2-交易成功,3-交易失败)

		/** 设置交易金额 **/
		BigDecimal amount = new BigDecimal(request.getString(4));
		amount = amount.divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_DOWN);
		bean.setAmount(amount);

		/** 设置流水号 **/
		bean.setTraceno(request.getString(11));

		/** 设置批次号 **/
		if (request.hasField(60) && request.getString(60).length() >= 8) {
			bean.setBatchno(request.getString(60).substring(2, 8));
		}

		/** 设置交易地址 **/
		if (request.hasField(62)) {
			String field62 = request.getString(62);
			field62 = new String(ISOUtil.hex2byte(field62));
			bean.setAddress(LBSUtil.query(field62));
		}

		/** 设置交易的机身号 **/
		bean.setSerialno(field51.get("DF01"));
		return bean;
	}

	/**
	 * 构造银行卡的交易信息
	 *
	 * @param request
	 *            POS机的请求报文
	 * @param date
	 *            POS机请求的时间
	 * @param term
	 *            平台终端信息
	 * @param field51
	 *            POS上送的51域信息(里面包含POS机的TUSN号)
	 * @return
	 * @throws Exception
	 */
	private BankTransBean buildCardSaleTrans(ISOMsg request, Date date, TermInfoBean term, Map<String, String> field51) throws Exception {
		BankTransBean bean = new BankTransBean();
		bean.setBranchno(term.getBranchno());
		bean.setBranchName(term.getBranchName());
		bean.setAgentno(term.getAgentno());
		bean.setAgentName(term.getAgentName());
		bean.setMerchno(request.getString(42));
		bean.setTermno(request.getString(41));
		bean.setTransDate(DATE_FORMAT.format(date));
		bean.setTransTime(TIME_FORMAT.format(date));
		bean.setCodeMemo(I18nUtil.getMessage("txn.type.sale"));
		bean.setMerchName(term.getMerchName());
		bean.setStatus(TransStatusEnum.PENDING.getCode());// 交易状态(1-处理中,2-交易成功,3-交易失败)

		/** 设置输入方式 **/
		if (request.hasField(22)) {
			bean.setInputType(Integer.parseInt(request.getString(22)));
		}

		/** 设置交易金额 **/
		BigDecimal amount = new BigDecimal(request.getString(4));
		amount = amount.divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_DOWN);
		bean.setAmount(amount);

		/** 设置流水号 **/
		bean.setTraceno(request.getString(11));

		/** 设置批次号 **/
		if (request.hasField(60) && request.getString(60).length() >= 8) {
			bean.setBatchno(request.getString(60).substring(2, 8));
		}

		/** 设置银行卡信息 **/
		if (request.hasField(2)) {
			bean.setCardno(request.getString(2));
		} else {
			if (request.hasField(35)) {
				JSONObject remark = JSONObject.parseObject(term.getRemark());
				JSONObject sign = remark.getJSONObject("sign");
				logger.info("磁道密钥 ==> " + sign.getString("tek"));
				byte[] tek = ISOUtil.hex2byte(sign.getString("tek"));
				logger.info("磁道密文 ==> " + request.getString(35));
				byte[] src = ISOUtil.hex2byte(request.getString(35));
				byte[] res = Des.decrypt(tek, src);
				String track = ISOUtil.byte2hex(res).toUpperCase();
				logger.info("磁道明文 ==> " + track);
				int index = track.indexOf("D");
				if (index > 13) {
					bean.setCardno(track.substring(0, index));
				} else {
					logger.error("磁道信息解密失败:" + track);
				}
			}
		}

		/** 查询卡BIN信息 **/
//		if (!StrUtil.isEmpty(bean.getCardno())) {
//			CardBinBean cardBin = cardBinService.getByCardno(bean.getCardno());
//			if (cardBin == null) {
//				logger.error("Can Not Find Card BIN");
//			} else {
//				bean.setCardType(cardBin.getCardType());// 银行卡类型
//				bean.setBankCode(cardBin.getBankId());// 银行代码
//				bean.setBankName(cardBin.getBankName());// 银行名称
//			}
//		}
//
//		bean.setCardType(CardTypeEnum.CREDIT.getCode());

		/** 设置交易地址 **/
		if (request.hasField(62)) {
			String field62 = request.getString(62);
			field62 = new String(ISOUtil.hex2byte(field62));
			bean.setAddress(LBSUtil.query(field62));
		}

		/** 设置交易的机身号 **/
		bean.setSerialno(field51.get("DF01"));
		return bean;
	}

	/**
	 * 构造撤销的交易信息
	 *
	 * @param request
	 *            POS机的请求报文
	 * @param date
	 *            POS机请求的时间
	 * @param term
	 *            平台终端信息
	 * @param field51
	 *            POS上送的51域信息(里面包含POS机的TUSN号)
	 * @return
	 * @throws Exception
	 */
	private BankTransBean buildCardVoidTrans(ISOMsg request, Date date, TermInfoBean term, Map<String, String> field51) throws Exception {
		BankTransBean bean = new BankTransBean();
		bean.setBranchno(term.getBranchno());
		bean.setBranchName(term.getBranchName());
		bean.setAgentno(term.getAgentno());
		bean.setAgentName(term.getAgentName());
		bean.setMerchno(request.getString(42));
		bean.setTermno(request.getString(41));
		bean.setTransDate(DATE_FORMAT.format(date));
		bean.setTransTime(TIME_FORMAT.format(date));
		bean.setCodeMemo(I18nUtil.getMessage("txn.type.void"));
		bean.setMerchName(term.getMerchName());
		bean.setStatus(TransStatusEnum.PENDING.getCode());// 交易状态(1-处理中,2-交易成功,3-交易失败)

		/** 设置输入方式 **/
		if (request.hasField(22)) {
			bean.setInputType(Integer.parseInt(request.getString(22)));
		}

		/** 设置交易金额 **/
		BigDecimal amount = new BigDecimal(request.getString(4));
		amount = amount.divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_DOWN);
		bean.setAmount(amount);

		/** 设置流水号 **/
		bean.setTraceno(request.getString(11));

		/** 设置批次号 **/
		if (request.hasField(60) && request.getString(60).length() >= 8) {
			bean.setBatchno(request.getString(60).substring(2, 8));
		}

		/** 设置银行卡信息 **/
		if (request.hasField(2)) {
			bean.setCardno(request.getString(2));
		}

		/** 设置交易地址 **/
		if (request.hasField(62)) {
			String field62 = request.getString(62);
			field62 = new String(ISOUtil.hex2byte(field62));
			bean.setAddress(LBSUtil.query(field62));
		}


		/** 设置交易的机身号 **/
		bean.setSerialno(field51.get("DF01"));
		return bean;
	}

	/**
	 * 构造退货的交易信息
	 *
	 * @param request
	 *            POS机的请求报文
	 * @param date
	 *            POS机请求的时间
	 * @param term
	 *            平台终端信息
	 * @param field51
	 *            POS上送的51域信息(里面包含POS机的TUSN号)
	 * @return
	 * @throws Exception
	 */
	private BankTransBean buildCardRefundTrans(ISOMsg request, Date date, TermInfoBean term, Map<String, String> field51) throws Exception {
		BankTransBean bean = new BankTransBean();
		bean.setBranchno(term.getBranchno());
		bean.setBranchName(term.getBranchName());
		bean.setAgentno(term.getAgentno());
		bean.setAgentName(term.getAgentName());
		bean.setMerchno(request.getString(42));
		bean.setTermno(request.getString(41));
		bean.setTransDate(DATE_FORMAT.format(date));
		bean.setTransTime(TIME_FORMAT.format(date));
		bean.setCodeMemo(I18nUtil.getMessage("txn.type.void"));
		bean.setMerchName(term.getMerchName());
		bean.setStatus(TransStatusEnum.PENDING.getCode());// 交易状态(1-处理中,2-交易成功,3-交易失败)

		/** 设置输入方式 **/
		if (request.hasField(22)) {
			bean.setInputType(Integer.parseInt(request.getString(22)));
		}

		/** 设置交易金额 **/
		BigDecimal amount = new BigDecimal(request.getString(4));
		amount = amount.divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_DOWN);
		bean.setAmount(amount);

		/** 设置流水号 **/
		bean.setTraceno(request.getString(11));

		/** 设置批次号 **/
		if (request.hasField(60) && request.getString(60).length() >= 8) {
			bean.setBatchno(request.getString(60).substring(2, 8));
		}

		/** 设置银行卡信息 **/
		if (request.hasField(2)) {
			bean.setCardno(request.getString(2));
		}

		/** 设置交易地址 **/
		if (request.hasField(62)) {
			String field62 = request.getString(62);
			field62 = new String(ISOUtil.hex2byte(field62));
			bean.setAddress(LBSUtil.query(field62));
		}


		/** 设置交易的机身号 **/
		bean.setSerialno(field51.get("DF01"));
		return bean;
	}


	/**
	 * 构造冲正的交易信息<br/>
	 * 消费冲正和撤销冲正共用此方法
	 *
	 * @param request
	 *            POS机的请求报文
	 * @param date
	 *            POS机请求的时间
	 * @param term
	 *            平台终端信息
	 * @param field51
	 *            POS上送的51域信息(里面包含POS机的TUSN号)
	 * @param type
	 *            交易类型
	 * @return
	 * @throws Exception
	 */
	private BankTransBean buildReversalTrans(ISOMsg request, Date date, TermInfoBean term, Map<String, String> field51, Type type) throws Exception {
		BankTransBean bean = new BankTransBean();
		bean.setBranchno(term.getBranchno());
		bean.setBranchName(term.getBranchName());
		bean.setAgentno(term.getAgentno());
		bean.setAgentName(term.getAgentName());
		bean.setMerchno(request.getString(42));
		bean.setTermno(request.getString(41));
		bean.setTransDate(DATE_FORMAT.format(date));
		bean.setTransTime(TIME_FORMAT.format(date));
		bean.setCodeMemo(type.getName());
		bean.setMerchName(term.getMerchName());
		bean.setStatus(TransStatusEnum.PENDING.getCode());// 交易状态(1-处理中,2-交易成功,3-交易失败)

		/** 设置输入方式 **/
		if (request.hasField(22)) {
			bean.setInputType(Integer.parseInt(request.getString(22)));
		}

		/** 设置交易金额 **/
		BigDecimal amount = new BigDecimal(request.getString(4));
		amount = amount.divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_DOWN);
		bean.setAmount(amount);

		/** 设置流水号 **/
		bean.setTraceno(request.getString(11));

		/** 设置批次号 **/
		if (request.hasField(60) && request.getString(60).length() >= 8) {
			bean.setBatchno(request.getString(60).substring(2, 8));
		}

		/** 设置银行卡信息 **/
		if (request.hasField(2)) {
			bean.setCardno(request.getString(2));
		}

		/** 保存冲正原因码(39域) - 需要在prepare方法中通过context保存 **/
        /** 设置交易地址 **/
		if (request.hasField(62)) {
			String field62 = request.getString(62);
			field62 = new String(ISOUtil.hex2byte(field62));
			bean.setAddress(LBSUtil.query(field62));
		}

		/** 设置交易的机身号 **/
		bean.setSerialno(field51.get("DF01"));
		return bean;
	}
}
