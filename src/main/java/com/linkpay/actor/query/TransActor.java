package com.linkpay.actor.query;

import java.io.Serializable;

import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOUtil;
import org.jpos.transaction.Context;

import com.linkpay.actor.AbstractActor;
import com.linkpay.bank.bean.BankTransBean;
import com.linkpay.bank.service.BankTransService;
import com.linkpay.framework.util.I18nUtil;
import com.linkpay.framework.util.StrUtil;
import com.linkpay.trans.TransStatusEnum;
import com.linkpay.type.Type;
import com.linkpay.util.ContextUtil;

/**
 * 查询原交易信息
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-3 下午1:42:32
 */
public class TransActor extends AbstractActor {

	/**
	 * 交易的业务处理层
	 */
	private BankTransService transService = new BankTransService(logger);

	@Override
	public int prepare(long id, Serializable serializable) {
		Context context = (Context) serializable;
		Type type = ContextUtil.getPosMsgType(context);
		ISOMsg request = ContextUtil.getPosRequestMsg(context);
		try {
			if (type.isQuery()) {// 聚合支付查询
				return queryByTraceno(context, request);
			} else if (type.isEleSignOrTicket()) {// 电子小票和电子签名
				return queryByRefno(context, request);
			} else if (type.isVoid()) {// 消费撤销
				return queryForVoid(context, request);
			} else if (type.isRefund()) {// 退货
				return queryForRefund(context, request);
			}else if (type.isCardSaleReversal()) {// 消费冲正
				return queryForCardSaleReversal(context, request);
			} else if (type.isCardVoidReversal()) {// 撤销冲正
				return queryForCardVoidReversal(context, request);
			} else {
				ContextUtil.putRespInfo(context, cfg, I18nUtil.getMessage("transaction.query.unsupported"));
				return ABORTED | NO_JOIN;
			}
		} catch (Exception e) {
			ContextUtil.putRespInfo(context, cfg, I18nUtil.getMessage("transaction.query.failed"));
			logger.error("原交易查询失败", e);
			return ABORTED | NO_JOIN;
		}
	}

	/**
	 * 根据61域的信息查询原交易信息<br/>
	 * 用于聚合支付查询
	 *
	 * @param context
	 * @param request
	 * @return
	 * @throws Exception
	 */
	private int queryByTraceno(Context context, ISOMsg request) throws Exception {
		String termno = request.getString(41);
		String merchno = request.getString(42);
		String field61 = request.getString(61);
		String batchno = field61.substring(0, 6);
		String traceno = field61.substring(6, 12);
		BankTransBean trans = transService.getByTraceno(merchno, termno, batchno, traceno);
		if (trans == null) {
			throw new Exception(I18nUtil.getMessage("transaction.not.found"));
		}
		ContextUtil.putOrialTrans(context, trans);
		if(trans.getStatus() == TransStatusEnum.PENDING.getCode()
				&& ("00".equals(trans.getRespCode()) || "D8".equals(trans.getRespCode()))
				&& StrUtil.isEmpty(trans.getSettleDate())){
			//尚未生成二维码
			ContextUtil.putRespInfo(context, "D8", I18nUtil.getMessage("transaction.pending.scan"));
			return ABORTED | NO_JOIN;
		}else{
			return PREPARED | NO_JOIN;
		}
	}

	/**
	 * 根据37域的信息查询原交易信息<br/>
	 * 用于电子签名和电子小票
	 *
	 * @param context
	 * @param request
	 * @return
	 * @throws Exception
	 */
	private int queryByRefno(Context context, ISOMsg request) throws Exception {
		String refno = request.getString(37);
		refno = new String(ISOUtil.hex2byte(refno));
		BankTransBean trans = transService.getByRefno(refno);
		if (trans == null) {
			throw new Exception(I18nUtil.getMessage("transaction.not.found"));
		}
		ContextUtil.putOrialTrans(context, trans);
		return PREPARED | NO_JOIN;
	}

	/**
	 * 查询消费撤销的原交易信息<br/>
	 * 根据61域(原批号+原流水号)查询原消费交易
	 *
	 * @param context
	 * @param request
	 * @return
	 * @throws Exception
	 */
	private int queryForVoid(Context context, ISOMsg request) throws Exception {
		String termno = request.getString(41);
		String merchno = request.getString(42);
		String field61 = request.getString(61);
		String batchno = field61.substring(0, 6);
		String traceno = field61.substring(6, 12);
		BankTransBean trans = transService.getByTraceno(merchno, termno, batchno, traceno);
		if (trans == null) {
			throw new Exception(I18nUtil.getMessage("transaction.not.found"));
		}
		/** 验证原交易状态：只有成功的交易才能撤销 **/
		if (trans.getStatus() != TransStatusEnum.SUCCESS.getCode()) {
			throw new Exception(I18nUtil.getMessage("transaction.original.not.success"));
		}
		ContextUtil.putOrialTrans(context, trans);
		return PREPARED | NO_JOIN;
	}

	/**
	 * 查询退货的原交易信息<br/>
	 * 根据61域(原批号+原流水号)查询原消费交易
	 *
	 * @param context
	 * @param request
	 * @return
	 * @throws Exception
	 */
	private int queryForRefund(Context context, ISOMsg request) throws Exception {
		String termno = request.getString(41);
		String merchno = request.getString(42);
		String field61 = request.getString(61);
		String batchno = field61.substring(0, 6);
		String traceno = field61.substring(6, 12);
		BankTransBean trans = transService.getByTraceno(merchno, termno, batchno, traceno);
		if (trans == null) {
			throw new Exception(I18nUtil.getMessage("transaction.not.found"));
		}
		/** 验证原交易状态：只有成功的交易才能撤销 **/
		if (trans.getStatus() != TransStatusEnum.SUCCESS.getCode()) {
			throw new Exception(I18nUtil.getMessage("transaction.original.not.success"));
		}
		ContextUtil.putOrialTrans(context, trans);
		return PREPARED | NO_JOIN;
	}
	/**
	 * 查询冲正的原交易信息<br/>
	 * 根据11域(原流水号) 根据60.2原批号查询原交易
	 *
	 *
	 * @param context
	 * @param request
	 * @return
	 * @throws Exception
	 */
	private int queryForCardSaleReversal(Context context, ISOMsg request) throws Exception {
		String traceno = request.getString(11);
		String termno = request.getString(41);
		String merchno = request.getString(42);
		String field60 = request.getString(60);
		String batchno = field60.substring(2, 8);
		BankTransBean trans = transService.getByTraceno(merchno, termno, batchno, traceno);
		if (trans == null) {
			logger.info("Sale transaction not found");
			throw new Exception(I18nUtil.getMessage("transaction.not.found"));
		}

		/** 验证原交易状态：只有成功的交易才能冲正 **/
		if (trans.getStatus() == TransStatusEnum.REVERSED.getCode()) {
			logger.info("The sale transaction had been reversed.");
			ContextUtil.putRespInfo(context, "00", I18nUtil.getMessage("response.success"));
			return ABORTED | NO_JOIN;
		}
		ContextUtil.putOrialTrans(context, trans);
		return PREPARED | NO_JOIN;
	}

	/**
	 * 查询冲正的原交易信息<br/>
	 * 根据61域(原批号+11域原流水号)查询原交易
	 *
	 * @param context
	 * @param request
	 * @return
	 * @throws Exception
	 */
	private int queryForCardVoidReversal(Context context, ISOMsg request) throws Exception {
		String traceno = request.getString(11);
		String termno = request.getString(41);
		String merchno = request.getString(42);
		String field60 = request.getString(60);
		String batchno = field60.substring(2, 8);
		BankTransBean trans = transService.getByTraceno(merchno, termno, batchno, traceno);
		if (trans == null) {
			logger.info("Void transaction not found");
			throw new Exception(I18nUtil.getMessage("transaction.not.found"));
		}

		/** 验证原交易状态：只有成功的交易才能冲正 **/
		if (trans.getStatus() == TransStatusEnum.REVERSED.getCode()) {
			logger.info("The void transaction had been reversed.");
			ContextUtil.putRespInfo(context, "00", I18nUtil.getMessage("response.success"));
			return ABORTED | NO_JOIN;
		}
		ContextUtil.putOrialTrans(context, trans);
		return PREPARED | NO_JOIN;
	}

}
