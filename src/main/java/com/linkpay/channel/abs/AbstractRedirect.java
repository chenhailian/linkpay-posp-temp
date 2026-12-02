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
	 * 渠道密钥管理组件
	 */
	protected ChannelKeyManager keyManager = getChannelKeyManager();
	/**
	 * 渠道通讯连接器组件
	 */
	protected ChannelConnector connector = getChannelConnector();
	/**
	 * 渠道处理的接口
	 */
	protected Handler handler = getChannelHandler();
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
	public ISOMsg execute(Context context) throws Exception {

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

		/** 判断是否使用HTTP协议 **/
		if (isHttpProtocol()) {
			// HTTP协议：调用executeHttpTransaction，然后将ResponseEntity转换为8583格式
			ResponseEntity responseEntity = executeHttpTransaction(context);
			return convertResponseEntityToISOMsg(responseEntity, type, trans, merch);
		} else {
			// 8583协议：原有逻辑
			return execute8583Transaction(context, type, refno, trans, channel, merch, term, sign);
		}
	}

	/**
	 * 执行8583协议交易（原有逻辑）
	 */
	protected ISOMsg execute8583Transaction(Context context, Type type, String refno,
			BankTransBean trans, BankChannelBean channel, BankMerchBean merch,
			TermInfoBean term, KeyState sign) throws Exception {

		/** 发送交易报文给渠道 **/
		ISOMsg request = new ISOMsg();
		request.setPackager(handler.getBodyPackager());
		buildByContext(context, sign, new Iso8583Message(request), merch, term);
		updateChannelTraceno(sign, request, trans, type);

		if ("0200690000".equals(type.getCode()) && !directCode() && !"0940".equals(type.getName())) {
			return buildEmptyQrcode(request, refno);
		}

		/** 发送报文给渠道方，并接收数据返回 **/
		ISOMsg response = sendRequest(context, request, channel, refno);
		if (response == null) {
			return null;
		}

		/** 设置渠道交易的参考号 **/
		updateChannelRefno(response, trans, type);

		/** 验证渠道返回的MAC是否正确 **/
		if (response.hasField(64)) {
			macValid(new Iso8583Message(response), sign);
		}
		return response;
	}

	/**
	 * 通过渠道通讯连接器发送 8583 报文并同步接收响应。
	 *
	 * <p>
	 * 将 {@code ISOMsg} 包装为协议中立的 {@link Message} 后交给连接器发送，
	 * 再把响应还原为 {@code ISOMsg}。这是切流后交易报文收发的统一出口。
	 * </p>
	 *
	 * @param context 交易上下文
	 * @param request 8583 请求报文
	 * @param channel 渠道信息
	 * @param refno 平台参考号（作为报文头第 2 域）
	 * @return 8583 响应报文，超时返回 null
	 * @throws Exception 通讯失败
	 */
	protected ISOMsg sendRequest(Context context, ISOMsg request, BankChannelBean channel, String refno) throws Exception {
		Message respMsg = connector.send(context, new Iso8583Message(request), channel, refno);
		if (respMsg == null) {
			return null;
		}
		if (!(respMsg instanceof Iso8583Message)) {
			throw new IllegalArgumentException("期望 Iso8583Message，实际为 " + respMsg.getClass().getName());
		}
		return ((Iso8583Message) respMsg).unwrap();
	}

	/**
	 * 判断是否使用HTTP协议
	 * 子类可以重写此方法来指定协议类型
	 *
	 * @return true表示使用HTTP协议，false表示使用8583协议
	 */
	protected boolean isHttpProtocol() {
		return false;
	}

	/**
	 * 执行HTTP协议交易
	 * HTTP渠道需要重写此方法实现具体的HTTP交易逻辑
	 *
	 * @param context 上下文
	 * @return 响应实体
	 * @throws Exception
	 */
	protected ResponseEntity executeHttpTransaction(Context context) throws Exception {
		throw new UnsupportedOperationException("HTTP protocol not supported in this channel");
	}

	/**
	 * 将ResponseEntity转换为ISOMsg格式
	 * 用于HTTP协议响应转换为8583格式，返回给POS终端
	 *
	 * @param entity 响应实体
	 * @param type 交易类型
	 * @param trans 交易信息
	 * @return 8583格式的响应报文
	 * @throws Exception
	 */
	protected ISOMsg convertResponseEntityToISOMsg(ResponseEntity entity, Type type, BankTransBean trans, BankMerchBean merch) throws Exception {
		throw new UnsupportedOperationException("Response conversion not implemented");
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
	protected ISOMsg buildEmptyQrcode(ISOMsg request, String refno) throws Exception {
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
		KeyState down = keyManager.downKey(context, merch, refno);
		KeyStateCodec.encode(remark, down);
		/** 重置交易流水表中的渠道商户号和渠道终端号 **/
//		if (type.isSale()) {
//			if (trans != null) {
//				transService.updateChannelRoute(trans.getId(), channel.getChannelCode(), channel.getChannelName(), merch.getChannelDeviceid(), merch.getChannelMerchno(), merch.getChannelTermno());
//			}
//		}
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
			if(keyManager.chkIfSignIn(sign)){
				hasWorkKey = true;
			}
		}
		if (!remark.containsKey("sign") || !hasWorkKey) {
			sign = keyManager.signIn(context, merch, refno);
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
	private void updateChannelRefno(ISOMsg response, BankTransBean trans, Type type) throws SQLException {
		if (type.isSale()) {
			if (trans != null && response.hasField(37)) {
				String channelRefno = response.getString(37);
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
	public void buildResponseEntity(ResponseEntity entity, ISOMsg response) throws Exception {
		if (response == null) {
			entity.setRespCode("98");
			entity.setMessage(I18nUtil.getMessage("response.timeout"));
		} else {
			entity.setRespCode(response.getString(39));
			if ("00".equals(entity.getRespCode())) {
				entity.setMessage(I18nUtil.getMessage("response.success"));
			} else {
				if (response.hasField(56)) {
					String field56 = response.getString(56);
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
