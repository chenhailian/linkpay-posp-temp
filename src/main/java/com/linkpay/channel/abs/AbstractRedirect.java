package com.linkpay.channel.abs;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jpos.iso.ISOException;
import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOUtil;
import org.jpos.transaction.Context;

import com.linkpay.bank.bean.BankChannelBean;
import com.linkpay.bank.bean.BankMerchBean;
import com.linkpay.bank.bean.BankTransBean;
import com.linkpay.bank.service.BankMerchService;
import com.linkpay.bank.service.BankTransService;
import com.linkpay.channel.inter.ChannelRedirect;
import com.linkpay.channel.inter.Handler;
import com.linkpay.context.TxnContext;
import com.linkpay.framework.crypto.Des;
import com.linkpay.framework.util.I18nUtil;
import com.linkpay.framework.util.StrUtil;
import com.linkpay.gateway.channel.ChannelConnector;
import com.linkpay.gateway.channel.ChannelKeyManager;
import com.linkpay.gateway.key.KeyState;
import com.linkpay.gateway.key.KeyStateCodec;
import com.linkpay.gateway.message.Iso8583Message;
import com.linkpay.gateway.message.Message;
import com.linkpay.term.bean.TermInfoBean;
import com.linkpay.type.Type;

import com.alibaba.fastjson2.JSONObject;

/**
 * 转发给渠道的抽象类
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-4 上午10:38:46
 */
public abstract class AbstractRedirect implements ChannelRedirect {

	/**
	 * 日志对象
	 */
	protected Log logger = getLogger();
	/**
	 * 渠道商户的业务处理层
	 */
	protected BankMerchService merchService = new BankMerchService(logger);
	/**
	 * 渠道订单的业务处理层
	 */
	protected BankTransService transService = new BankTransService(logger);

	/**
	 * 获取日志对象
	 *
	 * @return
	 */
	protected Log getLogger() {
		return LogFactory.getLog(AbstractRedirect.class);
	}

	/**
	 * 发送交易报文给渠道<br/>
	 * 发送之前，判断是否需要进行主密钥下载和签到
	 */
	@Override
	public Message execute(Context context) throws Exception {

		TxnContext txn = TxnContext.of(context);
		Type type = txn.posMsgType();
		String refno = txn.refno();
		BankTransBean trans = null;

		BankChannelBean channel = txn.channelInfo();
		BankMerchBean merch = txn.channelMerch();
		TermInfoBean term = txn.platformTerm();

		if(type != null && type.isPayment()){
			trans = txn.trans();
		}else if(type != null && type.isReversal()){
			trans = txn.orialTrans();
		}


		/** 交易前的预处理(主密钥下载和签到) **/
		JSONObject remark = initialMerchRemark(context, channel, merch, trans, type, refno);
		KeyState sign = getTermWorkKey(context, remark, merch, type, refno);

		/** 按协议执行交易转发（8583 走默认实现，HTTP/JSON 渠道覆写） **/
		return executeTransaction(context, type, refno, trans, channel, merch, term, sign);
	}

	/**
	 * 执行协议相关的交易转发（模板方法）。
	 *
	 * <p>
	 * 主密钥下载/签到等协议无关编排已在 {@link #execute} 中完成，
	 * 本方法只负责「构建请求 → 发送 → 校验 → 返回响应」的协议相关部分。
	 * 默认实现为 8583 逻辑；HTTP/JSON 渠道（如 cashup）覆写本方法走 JSON 逻辑。
	 * </p>
	 */
	protected Message executeTransaction(Context context, Type type, String refno,
			BankTransBean trans, BankChannelBean channel, BankMerchBean merch,
			TermInfoBean term, KeyState sign) throws Exception {
		return execute8583Transaction(context, type, refno, trans, channel, merch, term, sign);
	}

	/**
	 * 执行8583协议交易（原有逻辑）
	 */
	protected Message execute8583Transaction(Context context, Type type, String refno,
			BankTransBean trans, BankChannelBean channel, BankMerchBean merch,
			TermInfoBean term, KeyState sign) throws Exception {

		/** 发送交易报文给渠道 **/
		ISOMsg request = new ISOMsg();
		request.setPackager(getChannelHandler().getBodyPackager());
		buildByContext(context, sign, new Iso8583Message(request), merch, term);
		updateChannelTraceno(sign, request, trans, type);

		if ("0200690000".equals(type.getCode()) && !directCode() && !"0940".equals(type.getName())) {
			return buildEmptyQrcode(request, refno);
		}

		/** 发送报文给渠道方，并接收数据返回 **/
		Message response = sendRequest(context, request, channel, refno);
		if (response == null) {
			return null;
		}

		/** 设置渠道交易的参考号 **/
		updateChannelRefno(response, trans, type);

		/** 验证渠道返回的MAC是否正确 **/
		if (response.hasField(64)) {
			macValid(response, sign);
		}
		return response;
	}

	/**
	 * 通过渠道通讯连接器发送 8583 报文并同步接收响应。
	 *
	 * <p>将 {@code ISOMsg} 包装为协议中立的 {@link Message} 后交给连接器发送，
	 * 响应直接以 {@link Message} 返回，不再还原为 {@code ISOMsg}（协议中立贯穿到底）。</p>
	 *
	 * @param context 交易上下文
	 * @param request 8583 请求报文
	 * @param channel 渠道信息
	 * @param refno 平台参考号（作为报文头第 2 域）
	 * @return 协议中立响应报文，超时返回 null
	 * @throws Exception 通讯失败
	 */
	protected Message sendRequest(Context context, ISOMsg request, BankChannelBean channel, String refno) throws Exception {
		return getChannelConnector().send(context, new Iso8583Message(request), channel, refno);
	}

	/**
	 * 是否直接生成二维码
	 *
	 * @return
	 */
	protected boolean directCode() {
		return true;
	}

	/**
	 * 创建一个空的支付链接信息
	 *
	 * @return
	 */
	protected Message buildEmptyQrcode(ISOMsg request, String refno) throws Exception {
		return null;
	}

	/**
	 * 获取主密钥下载后的参数信息
	 *
	 * @return
	 * @throws Exception
	 */
	protected JSONObject initialMerchRemark(Context context, BankChannelBean channel, BankMerchBean merch, BankTransBean trans, Type type, String refno) throws Exception {
		/** 获取渠道商户的备注信息 **/
		JSONObject remark = null;
		if (StrUtil.isEmpty(merch.getRemark())) {
			remark = new JSONObject();
		} else {
			remark = JSONObject.parseObject(merch.getRemark());
		}

		if (!remark.containsKey("down")) {
			/** 下载渠道终端的主密钥 **/
			getTermMasterKey(context, remark, channel, merch, trans, type, refno);
		}
		merch.setRemark(remark.toJSONString());
		return remark;
	}

	/**
	 * 下载渠道终端的主密钥
	 *
	 * @param context
	 * @param remark
	 * @param channel
	 * @param merch
	 * @param trans
	 * @param type
	 * @param refno
	 * @return
	 * @throws Exception
	 */
	protected KeyState getTermMasterKey(Context context, JSONObject remark, BankChannelBean channel, BankMerchBean merch, BankTransBean trans, Type type, String refno) throws Exception {
		KeyState down = getChannelKeyManager().downKey(context, merch, refno);
		KeyStateCodec.encode(remark, down);
		/** 持久化下载密钥时解析出的渠道商户号/终端号/名称 **/
		merchService.updateMerchInfo(merch.getId(), merch.getChannelMerchno(), merch.getChannelTermno(), merch.getChannelMerchName());
		merch.setRemark(remark.toJSONString());
		merchService.updateRemark(merch.getId(), remark);
		return down;
	}

	/**
	 * 获取渠道终端的工作密钥
	 *
	 * @param context
	 * @param remark
	 * @param merch
	 * @param type
	 * @param refno
	 * @return
	 * @throws Exception
	 */
	protected KeyState getTermWorkKey(Context context, JSONObject remark, BankMerchBean merch, Type type, String refno) throws Exception {
		KeyState sign = null;

		/** 需要重新进行签到 **/
		boolean hasWorkKey = false;
		if(remark.containsKey("sign")){
			sign = KeyStateCodec.decode(remark);
			if(sign != null && sign.hasSignedIn()){
				hasWorkKey = true;
			}
		}
		if (!remark.containsKey("sign") || !hasWorkKey) {
			sign = getChannelKeyManager().signIn(context, merch, refno);
			KeyStateCodec.encode(remark, sign);
			merch.setRemark(remark.toJSONString());
		}
		sign = KeyStateCodec.decode(remark);

		/** 生成批次号和流水号 **/
		String batchno = sign.getBatchno();
		if (StrUtil.isEmpty(batchno) || !StrUtil.isInteger(batchno)) {
			batchno = "000001";
		}
		String traceno = sign.getTraceno();
		if (StrUtil.isEmpty(traceno) || !StrUtil.isInteger(traceno)) {
			traceno = "000001";
		}
		if (type.isSale()) {
			traceno = "000000" + (Integer.parseInt(traceno) + 1);
			traceno = traceno.substring(traceno.length() - 6);
		}
		sign.setBatchno(batchno);
		sign.setTraceno(traceno);
		KeyStateCodec.encode(remark, sign);
		merch.setRemark(remark.toJSONString());
		merchService.updateRemark(merch.getId(), remark);
		return sign;
	}

	/**
	 * 更新交易流水表中的渠道批次号和渠道流水号
	 *
	 * @param sign
	 * @param request
	 * @param trans
	 * @param type
	 * @throws SQLException
	 */
	private void updateChannelTraceno(KeyState sign, ISOMsg request, BankTransBean trans, Type type) throws SQLException {
		if (type.isSale()) {
			if (trans != null) {
				String channelBatchno = "";
				if (request.hasField(60)) {
					channelBatchno = request.getString(60);
					if (channelBatchno.length() >= 8) {
						channelBatchno = channelBatchno.substring(2, 8);
					} else {
						channelBatchno = sign.getBatchno();
					}
				} else {
					channelBatchno = sign.getBatchno();
				}
				transService.updateChannelTraceno(trans.getId(), channelBatchno, request.getString(11));
			}
		}
	}

	/**
	 * 设置渠道交易的参考号
	 *
	 * @param response
	 * @param trans
	 * @param type
	 * @throws SQLException
	 */
	private void updateChannelRefno(Message response, BankTransBean trans, Type type) throws SQLException {
		if (type.isSale()) {
			if (trans != null && response.hasField(37)) {
				String channelRefno = response.getField(37);
				channelRefno = new String(ISOUtil.hex2byte(channelRefno));
				transService.updateChannelRefno(trans.getId(), channelRefno);
			}
		}
	}

	/**
	 * 初始化响应信息的实体
	 *
	 * @param entity
	 * @param response
	 * @throws Exception
	 */
	public void buildResponseEntity(ResponseEntity entity, Message response) throws Exception {
		if (response == null) {
			entity.setRespCode("98");
			entity.setMessage(I18nUtil.getMessage("response.timeout"));
		} else {
			entity.setRespCode(response.getField(39));
			if ("00".equals(entity.getRespCode())) {
				entity.setMessage(I18nUtil.getMessage("response.success"));
			} else {
				if (response.hasField(56)) {
					String field56 = response.getField(56);
					String message = new String(ISOUtil.hex2byte(field56), StandardCharsets.UTF_8);
					entity.setMessage(message);
				} else {
					entity.setMessage(I18nUtil.getMessage("response.fail"));
				}
			}
		}
	}

	/**
	 * 对52域的银行卡密码进行转加密
	 *
	 * @param pos
	 * @param channel
	 * @param term
	 * @param channelTpk
	 * @throws ISOException
	 */
	protected void pinBlock(ISOMsg pos, Message channel, TermInfoBean term, String channelTpk) throws Exception {
		if (!pos.hasField(52)) {
			return;
		}
		byte[] field52 = ISOUtil.hex2byte(pos.getString(52));
		KeyState keyState = KeyStateCodec.decode(JSONObject.parseObject(term.getRemark()));
		String posTpk = keyState.getTpk();
		byte[] pinBlock = Des.decrypt(ISOUtil.hex2byte(posTpk), field52);
		byte[] res = Des.encrypt(ISOUtil.hex2byte(channelTpk), pinBlock);
		channel.setField(52, ISOUtil.byte2hex(res));
	}

	protected byte[] getPlainPinBlock(ISOMsg pos, TermInfoBean term) throws Exception{
		if (!pos.hasField(52)) {
			return null;
		}
		byte[] field52 = ISOUtil.hex2byte(pos.getString(52));
		KeyState keyState = KeyStateCodec.decode(JSONObject.parseObject(term.getRemark()));
		String posTpk = keyState.getTpk();
		byte[] pinBlock = Des.decrypt(ISOUtil.hex2byte(posTpk), field52);
		return pinBlock;
	}

	/**
	 * 获取渠道处理的实现类
	 *
	 * @return
	 */
	protected abstract Handler getChannelHandler();

	/**
	 * 获取渠道密钥管理组件
	 *
	 * @return
	 */
	protected abstract ChannelKeyManager getChannelKeyManager();

	/**
	 * 获取渠道通讯连接器组件
	 *
	 * @return
	 */
	protected abstract ChannelConnector getChannelConnector();

	/**
	 * 签名验证
	 *
	 * @throws Exception
	 */
	protected abstract void macValid(Message response, KeyState sign) throws Exception;

	/**
	 * 构造报文
	 *
	 * @param context
	 * @param sign
	 * @param request
	 * @param merch
	 * @param term
	 * @throws Exception
	 */
	protected abstract void buildByContext(Context context, KeyState sign, Message request, BankMerchBean merch, TermInfoBean term) throws Exception;

}
