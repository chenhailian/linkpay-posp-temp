package com.linkpay.actor.generate;

import java.io.Serializable;
import java.util.Date;
import java.util.Map;

import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOUtil;
import org.jpos.transaction.Context;

import com.linkpay.actor.AbstractActor;
import com.linkpay.bank.bean.BankOrderBean;
import com.linkpay.bank.service.BankOrderService;
import com.linkpay.framework.util.Config;
import com.linkpay.framework.util.I18nUtil;
import com.linkpay.type.Type;
import com.linkpay.util.ContextUtil;
import com.linkpay.util.LBSUtil;

import com.alibaba.fastjson.JSONObject;

/**
 * 报文入库<br/>
 * 1.创建订单信息<br/>
 * 2.生成参考号<br/>
 * 3.处理第51域的信息
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-3 下午1:42:32
 */
public class OrderActor extends AbstractActor {

	/**
	 * 订单信息
	 */
	private BankOrderService orderService = new BankOrderService(logger);

	@Override
	public int prepare(long id, Serializable serializable) {
		Context context = (Context) serializable;
		Type type = ContextUtil.getPosMsgType(context);
		ISOMsg request = ContextUtil.getPosRequestMsg(context);
		Date date = ContextUtil.getRequestDate(context);
		Map<String, String> field51 = ContextUtil.getPosField51(context);


		try {
			/** 创建订单信息 **/
			BankOrderBean order = buildByRequest(request, type, date, field51);
			int result = orderService.insert(order);
			logger.info("Create Order Information[" + result + "]:");
			ContextUtil.putOrder(context, order);

			/** 生成参考号 **/
			String refno = generateRefno(date, order.getId());
			logger.info("Order Number:" + refno);
			ContextUtil.putPlatformRefno(context, refno);
			orderService.updateRefno(order.getId(), refno);

			return PREPARED | NO_JOIN;
		} catch (Exception e) {
			ContextUtil.putRespInfo(context, cfg, I18nUtil.getMessage("order.creation.failed"));
			logger.error("Create Order Fail", e);
			return ABORTED | NO_JOIN;
		}
	}

	/**
	 * 生成订单的参考号
	 *
	 * @param date
	 * @param id
	 * @return
	 */
	private String generateRefno(Date date, int id) {
		String refno = "000000" + id;
		return dateFormat.format(date).substring(2) + refno.substring(refno.length() - 6);
	}

	/**
	 * 构造基础的交易信息
	 *
	 * @param request
	 *            请求报文
	 * @param type
	 *            交易类型
	 * @param date
	 *            交易时间
	 * @return
	 * @throws Exception
	 */
	private BankOrderBean buildByRequest(ISOMsg request, Type type, Date date, Map<String, String> field51) throws Exception {
		BankOrderBean bean = new BankOrderBean();
		/** 设置初始的机构和代理商信息，后续查询终端后会重置 **/
		bean.setBranchno(Config.getString("branch.no"));
		bean.setBranchName(Config.getString("branch.name"));
		bean.setAgentno(Config.getString("agent.no"));
		bean.setAgentName(Config.getString("agent.name"));
		bean.setTransDate(DATE_FORMAT.format(date));
		bean.setTransTime(TIME_FORMAT.format(date));
		bean.setCodeMemo(type.getName());

		/** 设置商户和终端号 **/
		bean.setMerchno(request.getString(42));
		bean.setMerchName(request.getString(43));
		bean.setTermno(request.getString(41));

		/** 设置批次号、流水号和原参考号 **/
		if (request.hasField(60)) {
			String batchno = request.getString(60);
			if (batchno.length() >= 8) {
				bean.setBatchno(batchno.substring(2, 8));
			}
		}
		bean.setTraceno(request.getString(11));

		/** 设置交易地址 **/
		if (type.isSale()) {
			if (request.hasField(62)) {
				String field62 = request.getString(62);
				field62 = new String(ISOUtil.hex2byte(field62));
				bean.setAddress(LBSUtil.query(field62));
			}
		}

		/** 设置交易的机身号 **/
		bean.setSerialno(field51.get("DF01"));

		/** 设置交易的备注信息 **/
		byte[] reqByte = request.pack();
		JSONObject obj = new JSONObject();
		obj.put("request", ISOUtil.byte2hex(reqByte));
		bean.setRemark(obj.toString());
		reqByte = null;
		return bean;
	}

}
