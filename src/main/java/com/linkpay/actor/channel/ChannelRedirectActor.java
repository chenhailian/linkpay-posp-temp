package com.linkpay.actor.channel;

import java.io.Serializable;
import java.sql.SQLException;

import org.jpos.iso.ISOException;
import org.jpos.iso.ISOMsg;
import org.jpos.transaction.Context;

import com.linkpay.actor.AbstractActor;
import com.linkpay.bank.bean.BankChannelBean;
import com.linkpay.bank.bean.BankMerchBean;
import com.linkpay.bank.service.BankMerchService;
import com.linkpay.channel.abs.ResponseEntity;
import com.linkpay.channel.inter.ChannelRedirect;
import com.linkpay.gateway.channel.Channel;
import com.linkpay.gateway.channel.ChannelRegistry;
import com.linkpay.channel.response.EleSignEntity;
import com.linkpay.channel.response.EleTicketEntity;
import com.linkpay.gateway.message.Iso8583Message;
import com.linkpay.gateway.message.Message;
import com.linkpay.context.TxnContext;
import com.linkpay.framework.util.I18nUtil;
import com.linkpay.framework.util.StrUtil;
import com.linkpay.type.Type;

import com.alibaba.fastjson2.JSONObject;

/**
 * 渠道交易
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-3 下午1:42:32
 */
public class ChannelRedirectActor extends AbstractActor {

	/**
	 * 渠道商户的业务处理层
	 */
	private BankMerchService merchService = new BankMerchService(logger);

	@Override
	public int prepare(long id, Serializable serializable) {
		Context context = (Context) serializable;
		TxnContext txn = TxnContext.of(context);
		Type type = txn.posMsgType();
		BankChannelBean channel = txn.channelInfo();
		BankMerchBean merch = txn.channelMerch();

		try {

			/** 获取渠道各个业务的实现类 **/
			ISOMsg response = null;
			ResponseEntity entity = null;
			Channel c = ChannelRegistry.get(channel.getAppCode());
			ChannelRedirect channelRedirect = c == null ? null : c.redirect(type.getTxnType());
			if (channelRedirect == null) {// 不支持该交易
				logger.warn("Unsupported Channel[" + type.getCode() + "/" + type.getName() + "]");
				if ("0900".equals(type.getCode())) {// 电子小票可能上游不支持
					response = buildSuccessMessage(txn, "00", I18nUtil.getMessage("response.success"));
					entity = buildSuccessEntity(txn, new EleTicketEntity(), "00", I18nUtil.getMessage("response.success"));
				} else if ("0920".equals(type.getCode())) {// 电子签名可能上游不支持
					response = buildSuccessMessage(txn, "00", I18nUtil.getMessage("response.success"));
					entity = buildSuccessEntity(txn, new EleSignEntity(), "00", I18nUtil.getMessage("response.success"));
				} else {
					response = buildSuccessMessage(txn, "40", I18nUtil.getMessage("transaction.unsupported"));
					entity = buildSuccessEntity(txn, new EleSignEntity(), "40", I18nUtil.getMessage("transaction.unsupported"));
					return ABORTED | NO_JOIN;
				}
			} else {
				/** 将数据转发给渠道，并接收渠道返回的数据 **/
				Message respMsg = channelRedirect.execute(context);
				// 协议中立层返回 Message，解析用 Message；下游 Actor 链仍用 ISOMsg，故就地还原
				response = respMsg == null ? null : ((Iso8583Message) respMsg).unwrap();
				txn.channelResponseMsg(response);
				entity = channelRedirect.parseResponse(respMsg);
				txn.channelResponseEntity(entity);
				if (response == null) {
					txn.respInfo(cfg.get("error-code"), I18nUtil.getMessage("channel.response.empty"));
					return ABORTED | NO_JOIN;
				}
			}

		} catch (Exception e) {
			txn.respInfo(cfg.get("error-code"), I18nUtil.getMessage("channel.transaction.failed"));
			logger.error("Channel Transaction Fail", e);
			return ABORTED | NO_JOIN;
		}
        return 0;
    }

	/**
	 * 构造虚拟的成功报文
	 * @param txn
	 * @param respCode
	 * @param message
	 * @return
	 * @throws ISOException
	 */
	private ISOMsg buildSuccessMessage(TxnContext txn, String respCode, String message) throws ISOException{
		ISOMsg response = new ISOMsg();
		response.set(39, respCode);
		txn.respInfo(respCode, message);
		return response;
	}

	/**
	 * 构造虚拟的成功实体
	 * @param txn
	 * @param entity
	 * @param respCode
	 * @param message
	 * @return
	 */
	private ResponseEntity buildSuccessEntity(TxnContext txn, ResponseEntity entity, String respCode, String message){
		entity.setRespCode(respCode);
		entity.setMessage(message);
		txn.channelResponseEntity(entity);
		return entity;
	}

}
