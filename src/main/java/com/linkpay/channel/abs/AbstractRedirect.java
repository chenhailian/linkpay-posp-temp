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
import com.linkpay.channel.inter.ChannelComm;
import com.linkpay.channel.inter.ChannelRedirect;
import com.linkpay.channel.inter.Handler;
import com.linkpay.framework.crypto.Des;
import com.linkpay.framework.util.I18nUtil;
import com.linkpay.framework.util.StrUtil;
import com.linkpay.term.bean.TermInfoBean;
import com.linkpay.type.Type;
import com.linkpay.util.ContextUtil;

import com.alibaba.fastjson.JSONObject;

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
	 * 渠道通讯的接口
	 */
	protected ChannelComm comm = getChannelComm();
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

		Type type = ContextUtil.getPosMsgType(context);
		String refno = ContextUtil.getPlatformRefno(context);
		BankTransBean trans = null;

		BankChannelBean channel = ContextUtil.getChannelInfo(context);
		BankMerchBean merch = ContextUtil.getChannelMerch(context);
		TermInfoBean term = ContextUtil.getPlatformTerm(context);

		if(type != null && type.isPayment()){
			trans = ContextUtil.getTrans(context);
		}else if(type != null && type.isReversal()){
			trans = ContextUtil.getOrialTrans(context);
		}


		/** 交易前的预处理(主密钥下载和签到) **/
		JSONObject remark = initialMerchRemark(context, channel, merch, trans, type, refno);
		JSONObject sign = getTermWorkKey(context, remark, merch, type, refno);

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
			TermInfoBean term, JSONObject sign) throws Exception {

		/** 发送交易报文给渠道 **/
		ISOMsg request = new ISOMsg();
		request.setPackager(handler.getBodyPackager());
		buildByContext(context, sign, request, merch, term);
		updateChannelTraceno(sign, request, trans, type);

		if ("0200690000".equals(type.getCode()) && !directCode() && !"0940".equals(type.getName())) {
			return buildEmptyQrcode(request, refno);
		}

		/** 发送报文给渠道方，并接收数据返回 **/
		ISOMsg response = comm.receiveBySend(context, request, channel, refno);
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
			JSONObject down = getTermMasterKey(context, remark, channel, merch, trans, type, refno);
			remark.put("down", down);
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
	protected JSONObject getTermMasterKey(Context context, JSONObject remark, BankChannelBean channel, BankMerchBean merch, BankTransBean trans, Type type, String refno) throws Exception {
		JSONObject down = comm.downKey(context, merch, refno);
		remark.put("down", down);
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
	protected JSONObject getTermWorkKey(Context context, JSONObject remark, BankMerchBean merch, Type type, String refno) throws Exception {
		JSONObject sign = null;

		/** 需要重新进行签到 **/
		boolean hasWorkKey = false;
		if(remark.containsKey("sign")){
			sign = remark.getJSONObject("sign");
			if(comm.chkIfSignIn(sign)){
				hasWorkKey = true;
			}
		}
		if (!remark.containsKey("sign") || !hasWorkKey) {
			sign = comm.signIn(context, merch, refno);
			remark.put("sign", sign);
			merch.setRemark(remark.toJSONString());
		}
		sign = remark.getJSONObject("sign");

		/** 生成批次号和流水号 **/
		String batchno = sign.getString("batchno");
		if (StrUtil.isEmpty(batchno) || !StrUtil.isInteger(batchno)) {
			batchno = "000001";
		}
		String traceno = sign.getString("traceno");
		if (StrUtil.isEmpty(traceno) || !StrUtil.isInteger(traceno)) {
			traceno = "000001";
		}
		if (type.isSale()) {
			traceno = "000000" + (Integer.parseInt(traceno) + 1);
			traceno = traceno.substring(traceno.length() - 6);
		}
		sign.put("batchno", batchno);
		sign.put("traceno", traceno);
		remark.put("sign", sign);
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
	private void updateChannelTraceno(JSONObject sign, ISOMsg request, BankTransBean trans, Type type) throws SQLException {
		if (type.isSale()) {
			if (trans != null) {
				String channelBatchno = "";
				if (request.hasField(60)) {
					channelBatchno = request.getString(60);
					if (channelBatchno.length() >= 8) {
						channelBatchno = channelBatchno.substring(2, 8);
					} else {
						channelBatchno = sign.getString("batchno");
					}
				} else {
					channelBatchno = sign.getString("batchno");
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
	protected void pinBlock(ISOMsg pos, ISOMsg channel, TermInfoBean term, String channelTpk) throws Exception {
		if (!pos.hasField(52)) {
			return;
		}
		byte[] field52 = ISOUtil.hex2byte(pos.getString(52));
		JSONObject remark = JSONObject.parseObject(term.getRemark());
		JSONObject sign = remark.getJSONObject("sign");
		String posTpk = sign.getString("tpk");
		byte[] pinBlock = Des.decrypt(ISOUtil.hex2byte(posTpk), field52);
		byte[] res = Des.encrypt(ISOUtil.hex2byte(channelTpk), pinBlock);
		channel.set(52, ISOUtil.byte2hex(res));
	}

	protected byte[] getPlainPinBlock(ISOMsg pos, TermInfoBean term) throws Exception{
		if (!pos.hasField(52)) {
			return null;
		}
		byte[] field52 = ISOUtil.hex2byte(pos.getString(52));
		JSONObject remark = JSONObject.parseObject(term.getRemark());
		JSONObject sign = remark.getJSONObject("sign");
		String posTpk = sign.getString("tpk");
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
	 * 获取渠道处理的实现类
	 *
	 * @return
	 */
	protected abstract ChannelComm getChannelComm();

	/**
	 * 签名验证
	 *
	 * @throws Exception
	 */
	protected abstract void macValid(ISOMsg response, JSONObject sign) throws Exception;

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
	protected abstract void buildByContext(Context context, JSONObject sign, ISOMsg request, BankMerchBean merch, TermInfoBean term) throws Exception;

}
