package com.linkpay.gateway.channel.impl.liaoyuan;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOUtil;
import org.jpos.transaction.Context;

import com.linkpay.bank.bean.BankChannelBean;
import com.linkpay.bank.bean.BankMerchBean;
import com.linkpay.channel.liaoyuan.LiaoYuanHandler;
import com.linkpay.context.TxnContext;
import com.linkpay.framework.crypto.Des;
import com.linkpay.gateway.channel.ChannelKeyManager;
import com.linkpay.gateway.key.KeyState;
import com.linkpay.gateway.key.KeyStateCodec;

import com.alibaba.fastjson2.JSONObject;

/**
 * 燎原渠道的密钥管理器（SPI 实现）。
 *
 * <p>
 * 承载燎原的「密钥」职责（主密钥下载 TMK、签到获取 TPK/TAK/TEK、密钥有效性判断）。
 * 通过注入的 {@link LiaoYuanConnector} 发送 0800 管理类报文，
 * 密钥校验算法（TMK/TPK/TAK/TEK 的 3DES 校验）与存量 {@code LiaoYuanComm.downKey/signIn} 一致。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public class LiaoYuanKeyManager implements ChannelKeyManager {

	/** 日志对象 */
	private static final Log logger = LogFactory.getLog(LiaoYuanKeyManager.class);

	/** 注入的通讯连接器 */
	private final LiaoYuanConnector connector;

	/** 字段编解码处理器 */
	private final LiaoYuanHandler handler = new LiaoYuanHandler();

	/** 主密钥下载和签到的时间格式 */
	private final SimpleDateFormat FULL_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

	/**
	 * 构造方法。
	 *
	 * @param connector 注入的通讯连接器（不能为空）
	 */
	public LiaoYuanKeyManager(LiaoYuanConnector connector) {
		if (connector == null) {
			throw new IllegalArgumentException("connector 不能为空");
		}
		this.connector = connector;
	}

	@Override
	public boolean chkIfSignIn(KeyState keyState) {
		return keyState != null && keyState.hasSignedIn();
	}

	@Override
	public boolean chkIfDownKey(KeyState keyState) {
		return keyState != null && keyState.hasDownloaded();
	}

	@Override
	public KeyState downKey(Context context, BankMerchBean merch, String refno) throws Exception {
		BankChannelBean channel = TxnContext.of(context).channelInfo();

		ISOMsg request = new ISOMsg();
		request.set(0, "0800");// 消息类型
		request.set(41, "00000000");// 受卡机终端标识码
		request.set(42, "000000000000000");//

		Map<String, String> posField51 = TxnContext.of(context).posField51();
		Map<String, String> channelField51 = new HashMap<String, String>();
		channelField51.put("DF01", posField51.get("DF01"));
		channelField51.put("DF02", posField51.get("DF02"));
		channelField51.put("DF20", "0");
		request.set(51, handler.buildField51(channelField51));

		request.set(60, "00000001410");// 00+批次号+410
		request.set(62, posField51.get("DF02").getBytes());//
		ISOMsg response = connector.send8583(context, request, channel, "0" + refno.substring(1));
		String respCode = response.getString(39);
		if (!"00".equals(respCode)) {
			throw new Exception(new String(ISOUtil.hex2byte(response.getString(56)), "GBK"));
		}

		String field62 = response.getString(62).toUpperCase();
		JSONObject remark = JSONObject.parseObject(channel.getRemark());
		byte[] tansferKey = ISOUtil.hex2byte(remark.getString("key"));
		byte[] cipher = ISOUtil.hex2byte(field62.substring(0, 32));
		byte[] tmkByte = Des.decrypt(tansferKey, cipher);
		byte[] zero = ISOUtil.hex2byte("0000000000000000");
		String check = ISOUtil.byte2hex(Des.encrypt(tmkByte, zero)).toUpperCase();
		if (check.startsWith(field62.substring(32))) {
			logger.info("主密钥校验成功[" + check + "]");
		} else {
			throw new Exception("主密钥校验失败");
		}

		merch.setChannelMerchno(response.getString(42));
		merch.setChannelTermno(response.getString(41));
		if (response.hasField(43)) {
			String merchName = response.getString(43);
			merchName = new String(ISOUtil.hex2byte(merchName), "GBK");
			merch.setChannelMerchName(merchName.trim());
		}
		context.put("merch", merch);

		Date date = new Date();
		KeyState down = new KeyState();
		down.setDownCode("00");
		down.setDownMsg("下载成功");
		down.setDownSn(posField51.get("DF02"));
		down.setTmk(ISOUtil.byte2hex(tmkByte).toUpperCase());
		down.setTrack("needless");
		down.setDownTime(FULL_FORMAT.format(date));
		return down;
	}

	@Override
	public KeyState signIn(Context context, BankMerchBean merch, String refno) throws Exception {
		BankChannelBean channel = TxnContext.of(context).channelInfo();

		ISOMsg request = new ISOMsg();
		request.set(0, "0800");// 消息类型
		request.set(11, "000001");// 受卡方系统跟踪号
		request.set(41, merch.getChannelTermno());// 受卡机终端标识码
		request.set(42, merch.getChannelMerchno());//

		Map<String, String> posField51 = TxnContext.of(context).posField51();
		Map<String, String> channelField46 = new HashMap<String, String>();
		channelField46.put("01", "02");
		channelField46.put("02", posField51.get("DF02"));
		channelField46.put("03", "000000000000");
		channelField46.put("04", "5680E5F7");
		channelField46.put("05", "V1.0.1  ");
		request.set(46, handler.buildField46(channelField46));//

		Map<String, String> channelField51 = new HashMap<String, String>();
		channelField51.put("DF01", posField51.get("DF01"));
		channelField51.put("DF02", posField51.get("DF02"));
		channelField51.put("DF20", "0");
		request.set(51, handler.buildField51(channelField51));

		request.set(60, "00000001004");// 00+批次号+004
		request.set(63, "01 ".getBytes());//
		ISOMsg response = connector.send8583(context, request, channel, "1" + refno.substring(1));
		String respCode = response.getString(39);
		if (!"00".equals(respCode)) {
			throw new Exception(new String(ISOUtil.hex2byte(response.getString(56)), "GBK"));
		}

		String field62 = response.getString(62).toUpperCase();
		KeyState keyState = KeyStateCodec.decode(JSONObject.parseObject(merch.getRemark()));
		logger.info("主密钥明文 ==> " + keyState.getTmk());
		byte[] tmkByte = ISOUtil.hex2byte(keyState.getTmk());
		byte[] zero = ISOUtil.hex2byte("0000000000000000");

		byte[] tpkCipher = ISOUtil.hex2byte(field62.substring(0, 32));
		byte[] tpkByte = Des.decrypt(tmkByte, tpkCipher);
		String tpkCheck = ISOUtil.byte2hex(Des.encrypt(tpkByte, zero)).toUpperCase();
		if (tpkCheck.startsWith(field62.substring(32, 40))) {
			logger.info("工作密钥TPK校验成功[" + tpkCheck + "]");
		} else {
			throw new Exception("工作密钥TPK校验失败");
		}

		byte[] takCipher = ISOUtil.hex2byte(field62.substring(40, 56));
		byte[] takByte = Des.decrypt(tmkByte, takCipher);
		String takCheck = ISOUtil.byte2hex(Des.encrypt(takByte, zero)).toUpperCase();
		if (takCheck.startsWith(field62.substring(72, 80))) {
			logger.info("工作密钥TAK校验成功[" + takCheck + "]");
		} else {
			throw new Exception("工作密钥TAK校验失败");
		}

		byte[] tekCipher = ISOUtil.hex2byte(field62.substring(80, 112));
		byte[] tekByte = Des.decrypt(tmkByte, tekCipher);
		String tekCheck = ISOUtil.byte2hex(Des.encrypt(tekByte, zero)).toUpperCase();
		if (tekCheck.startsWith(field62.substring(112, 120))) {
			logger.info("工作密钥TEK校验成功[" + tekCheck + "]");
		} else {
			throw new Exception("工作密钥TEK校验失败");
		}
		logger.info("签到成功，且校验成功!");

		Date date = new Date();
		KeyState sign = new KeyState();
		sign.setSignCode("00");
		sign.setSignMsg("签到成功");
		sign.setSignSn(posField51.get("DF02"));
		sign.setTpk(ISOUtil.byte2hex(tpkByte).toUpperCase());
		sign.setTpkcv(true);
		sign.setTak(ISOUtil.byte2hex(takByte).toUpperCase());
		sign.setTakcv(true);
		sign.setTek(ISOUtil.byte2hex(tekByte).toUpperCase());
		sign.setTekcv(true);
		sign.setSignTime(FULL_FORMAT.format(date));

		/** 判断是否需要变更批次号 **/
		if (response.getString(60).startsWith("00000001")) {
			sign.setBatchno("000001");
		} else {
			String batchno = response.getString(60);
			sign.setBatchno(batchno.substring(2, 8));
		}
		return sign;
	}
}
