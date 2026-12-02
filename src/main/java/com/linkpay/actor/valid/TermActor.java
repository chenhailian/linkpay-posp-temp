package com.linkpay.actor.valid;

import java.io.Serializable;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOUtil;
import org.jpos.transaction.Context;

import com.linkpay.actor.AbstractActor;
import com.linkpay.bank.bean.BankOrderBean;
import com.linkpay.bank.service.BankOrderService;
import com.linkpay.framework.util.I18nUtil;
import com.linkpay.framework.util.StrUtil;
import com.linkpay.term.bean.TermInfoBean;
import com.linkpay.term.service.TermInfoService;
import com.linkpay.type.Type;
import com.linkpay.util.ContextUtil;

/**
 * 终端信息检查
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-3 下午1:42:32
 */
public class TermActor extends AbstractActor {

	/**
	 * 终端信息的业务处理层
	 */
	private TermInfoService termService = new TermInfoService(logger);
	/**
	 * 订单信息的业务处理层
	 */
	private BankOrderService orderService = new BankOrderService(logger);

	@Override
	public int prepare(long id, Serializable serializable) {
		Context context = (Context) serializable;
		Type type = ContextUtil.getPosMsgType(context);
		ISOMsg request = ContextUtil.getPosRequestMsg(context);
		Map<String, String> field51 = ContextUtil.getPosField51(context);
		try {
			if ("0800410".equals(type.getCode())) {// 主密钥下载
				String field62 = request.getString(62);
				field62 = new String(ISOUtil.hex2byte(field62));
				logger.info("Dwonload Key with SN ==> " + field62);
				return queryBySerialno(context, field62, true);
			} else {
				if (field51.containsKey("DF01") && field51.containsKey("DF02")) {// 如果POS上送了序列号
					logger.info("TID TUSN[" + field51.get("DF02") + "],SN[" + field51.get("DF01") + "]");
					return queryBySerialno(context, field51.get("DF01"), false);
				} else {
					String termno = request.getString(41);
					String merchno = request.getString(42);
					return queryByTermno(context, merchno, termno);
				}
			}
		} catch (Exception e) {
			ContextUtil.putRespInfo(context, cfg, I18nUtil.getMessage("terminal.validation.failed"));
			logger.error("Terminal Validation Failed", e);
			return ABORTED | NO_JOIN;
		}
	}

	/**
	 * 根据商户号和终端号查询终端信息
	 *
	 * @param context
	 * @param merchno
	 *            商户号
	 * @param termno
	 *            终端号
	 * @param isKeyDown
	 *            是否属于主密钥下载请求
	 * @return
	 * @throws SQLException
	 */
	private int queryByTermno(Context context, String merchno, String termno) throws SQLException {
		List<TermInfoBean> termList = termService.listByTermno(merchno, termno);
		int termCount = termList.size();
		if (termCount == 0) {
			logger.error("No Terminal Information");
			ContextUtil.putRespInfo(context, cfg, I18nUtil.getMessage("terminal.not.found"));
			return ABORTED | NO_JOIN;
		} else if (termCount > 1) {
			logger.error("Found [" + termCount + "] Terminal Information");
			ContextUtil.putRespInfo(context, cfg, I18nUtil.getMessage("terminal.multiple.found"));
			return ABORTED | NO_JOIN;
		}
		TermInfoBean term = termList.get(0);
		logger.info("Terminal Info:\r\n" + term);
		ContextUtil.putPlatformTerm(context, term);

		/** 设置交易的商户名称 **/
		BankOrderBean order = ContextUtil.getOrder(context);
		if (order != null) {
			orderService.updateMerchInfo(order.getId(), term);
		}
		return PREPARED | NO_JOIN;
	}

	/**
	 * 通过机身号查询终端信息
	 *
	 * @param context
	 * @param serialno
	 *            机身号
	 * @return
	 * @throws SQLException
	 */
	private int queryBySerialno(Context context, String serialno, boolean isKeyDown) throws SQLException {
		List<TermInfoBean> termList = termService.getBySerialno(serialno);
		int termCount = termList.size();
		if (termCount == 0) {
			ContextUtil.putRespInfo(context, cfg, I18nUtil.getMessage("terminal.not.found"));
			if (isKeyDown) {// 如果是主密钥下载请求的话，需要调用主密钥下载接口从上游查询或者从业务系统查询商户号/终端号
				logger.warn("No Terminal Information, require user registration");
				return PREPARED | NO_JOIN;
			} else {
				logger.error("No Terminal Information");
				return ABORTED | NO_JOIN;
			}
		} else if (termCount > 1) {
			logger.error("Found [" + termCount + "] Terminal Information");
			ContextUtil.putRespInfo(context, cfg, I18nUtil.getMessage("terminal.multiple.found"));
			return ABORTED | NO_JOIN;
		} else {
			TermInfoBean term = termList.get(0);
			logger.info("Terminal Info:\r\n" + term);
			ContextUtil.putPlatformTerm(context, term);
			/** 设置交易的商户名称 **/
			BankOrderBean order = ContextUtil.getOrder(context);
			if (order != null) {
				orderService.updateMerchInfo(order.getId(), term);
			}

			/** 判断终端是否已经解绑 **/
			if (StrUtil.isEmpty(term.getMerchno())) {
				logger.info("Terminal Information Merchno Is Empty, Terminal Not Bound");
				ContextUtil.putRespInfo(context, cfg, I18nUtil.getMessage("terminal.not.bound"));
				return ABORTED | NO_JOIN;
			}
			return PREPARED | NO_JOIN;
		}
	}

}
