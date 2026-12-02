package com.linkpay.actor.query;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.linkpay.bank.bean.BankOrderBean;
import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOSource;
import org.jpos.iso.ISOUtil;
import org.jpos.transaction.Context;

import com.linkpay.actor.AbstractActor;
import com.linkpay.bank.bean.BankChannelBean;
import com.linkpay.bank.bean.BankMerchBean;
import com.linkpay.bank.bean.BankTransBean;
import com.linkpay.bank.service.BankChannelService;
import com.linkpay.bank.service.BankMerchService;
import com.linkpay.bank.service.BankTransService;
import com.linkpay.channel.channel.ChannelFactory;
import com.linkpay.channel.inter.ChannelRedirect;
import com.linkpay.channel.response.QrcodeEntity;
import com.linkpay.framework.util.I18nUtil;
import com.linkpay.framework.util.StrUtil;
import com.linkpay.term.bean.TermInfoBean;
import com.linkpay.term.service.TermInfoService;
import com.linkpay.type.Type;
import com.linkpay.util.ContextUtil;

/**
 * 查询渠道生成二维码
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-10-22 下午4:07:48
 */
public class QrcodeActor extends AbstractActor {

	/**
	 * 平台终端的业务处理层
	 */
	private TermInfoService termService = new TermInfoService(logger);
	/**
	 * 银行卡交易的业务处理层
	 */
	private BankTransService transService = new BankTransService(logger);
	/**
	 * 银行卡渠道商户的业务处理层
	 */
	private BankMerchService merchService = new BankMerchService(logger);
	/**
	 * 银行卡渠道的业务处理层
	 */
	private BankChannelService channelService = new BankChannelService(logger);

	@Override
	public int prepare(long id, Serializable serializable) {
		Context context = (Context) serializable;
		ISOMsg request = ContextUtil.getPosRequestMsg(context);
		ISOSource source = ContextUtil.getSource(context);
		try {
			/** 根据参考号查询交易信息 **/
			String field37 = request.getString(37);
			String refno = new String(ISOUtil.hex2byte(field37));
			BankTransBean trans = transService.getByRefno(refno);
			if (trans == null) {
				throw new Exception(I18nUtil.getMessage("order.not.found"));
			}
			if (!StrUtil.isEmpty(trans.getSettleDate()) && !StrUtil.isEmpty(trans.getPayUrl())) {
				request.setResponseMTI();
				request.set(39, "00");
				request.set(46, trans.getPayUrl().getBytes());
				return PREPARED | NO_JOIN;
			}

			/** 根据交易信息获取基础数据 **/
			BankChannelBean channel = channelService.getByChannelCode(trans.getChannelCode());
			BankMerchBean merch = merchService.getByChannelTermno(trans.getChannelMerchno(), trans.getChannelTermno());
//			TermInfoBean term = termService.getBySerialno(trans.getSerialno().substring(8)).get(0);
			TermInfoBean term = null;
			List<TermInfoBean> termList = termService.getBySerialno(trans.getSerialno());
			int termCount = termList.size();
			if (termCount == 0) {
				ContextUtil.putRespInfo(context, cfg, I18nUtil.getMessage("terminal.not.found"));
				logger.error("No Terminal Information");
				return ABORTED | NO_JOIN;
			} else if (termCount > 1) {
				logger.error("Found [" + termCount + "] Terminal Information");
				ContextUtil.putRespInfo(context, cfg, I18nUtil.getMessage("terminal.multiple.found"));
				return ABORTED | NO_JOIN;
			} else {
				term = termList.get(0);
				logger.info("Terminal Info:\r\n" + term);
				/** 判断终端是否已经解绑 **/
				if (StrUtil.isEmpty(term.getMerchno())) {
					logger.info("Terminal Information Merchno Is Empty, Terminal Not Bound");
					ContextUtil.putRespInfo(context, cfg, I18nUtil.getMessage("terminal.not.bound"));
					return ABORTED | NO_JOIN;
				}
			}

			/** 模拟原始的二维码下载请求 **/
			Type type = new Type();
			type.setCode("0200690000");
			type.setName("0940");

			/** 指定为二维码下载请求 **/
			request.set(22, "032");

			/** 设置机身号 **/
			Map<String, String> field51 = new HashMap<String, String>();
			field51.put("DF01", trans.getSerialno());
			request.set(51, posHandler.buildField51(field51));
			ContextUtil.putPosField51(context, field51);
			ContextUtil.putPosRequestMsg(context, request);

			/** 存储基础的数据 **/
			ChannelRedirect inter = ChannelFactory.query(channel, type);
			ContextUtil.putPosMsgType(context, type);
			ContextUtil.putPlatformRefno(context, refno);
			ContextUtil.putTrans(context, trans);
			ContextUtil.putChannelInfo(context, channel);
			ContextUtil.putChannelMerch(context, merch);
			ContextUtil.putPlatformTerm(context, term);

			/** 将请求发送给通道方，并接收其数据返回 **/
			ISOMsg response = inter.execute(context);
			QrcodeEntity entity = (QrcodeEntity) inter.parseResponse(response);
			if (entity.getStatus() == 1 && !StrUtil.isEmpty(entity.getPayUrl())) {
				request.setResponseMTI();
				request.set(39, "00");
				request.set(46, entity.getPayUrl().getBytes());

				/** 二维码生成成功,则更新系统里面的状态 **/
				Map<String, Object> param = new HashMap<String, Object>();
				param.put("id", trans.getId());
				param.put("respCode", "00");
				param.put("respMsg", I18nUtil.getMessage("response.processing"));
				param.put("id", trans.getId());
				param.put("status", entity.getStatus());
				param.put("authno", entity.getAuthno());
				param.put("settleDate", entity.getSettleDate());
				param.put("orderno", entity.getOrderno());
				param.put("ticketUrl", entity.getUrl());
				param.put("payUrl", entity.getPayUrl());
				transService.updateStatus(param);
				logger.info("参考号[" + refno + "]对应的真实二维码生成成功:\r\n" + entity.getPayUrl());
			} else {
				throw new Exception(entity.getMessage());
			}
			return PREPARED | NO_JOIN;
		} catch (Exception e) {
			logger.error("二维码生成失败", e);
			try {
				request.setResponseMTI();
				request.set(39, "ZZ");
				request.set(56, e.getMessage().getBytes(StandardCharsets.UTF_8));
			} catch (Exception ex) {
				ex.printStackTrace();
			}
			return ABORTED | NO_JOIN;
		} finally {
			try {
				request.unset(new int[] { 22, 37, 51, 63 });
				source.send(request);
				logger.info("响应完成");
			} catch (Exception e) {
				logger.info("响应失败", e);
			}
		}
	}
}
