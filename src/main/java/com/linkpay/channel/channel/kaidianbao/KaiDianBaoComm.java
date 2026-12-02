package com.linkpay.channel.channel.kaidianbao;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOUtil;
import org.jpos.transaction.Context;

import com.linkpay.bank.bean.BankChannelBean;
import com.linkpay.bank.bean.BankMerchBean;
import com.linkpay.channel.abs.AbstractComm;
import com.linkpay.channel.inter.Handler;
import com.linkpay.framework.crypto.Des;
import com.linkpay.util.ContextUtil;

import com.alibaba.fastjson.JSONObject;

/**
 * 开店宝的通讯类
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-4 下午7:16:52
 */
public class KaiDianBaoComm extends AbstractComm {

	@Override
	protected Handler getChannelHandler() {
		return new KaiDianBaoHandler();
	}

	@Override
	public boolean chkIfSignIn(JSONObject sign) {
        return sign.containsKey("tpk") && sign.containsKey("tak");
    }

	@Override
	public boolean chkIfDownKey(JSONObject down) {
		return false;
	}

	@Override
	public JSONObject downKey(Context context, BankMerchBean merch, String refno) throws Exception {
		KaiDianBaoHandler kaiDianBaoHandler = (KaiDianBaoHandler) handler;
		BankChannelBean channel = ContextUtil.getChannelInfo(context);

		ISOMsg request = new ISOMsg();
		request.set(0, "0800");// 消息类型

		Map<String, String> posField51 = ContextUtil.getPosField51(context);
		Map<String, String> channelField46 = new HashMap<String, String>();
		channelField46.put("04", "02");// 终端类型
		channelField46.put("05", posField51.get("DF01"));// 终端序列号
		channelField46.put("08", "V0.0.5.0");// 应用程序版本号
		request.set(46, kaiDianBaoHandler.buildField46(channelField46, false).getBytes());//

		request.set(53, "2610000000000000");//
		request.set(60, "00000001410");// 00+批次号+410
		ISOMsg response = receiveBySend(context, request, channel, "0" + refno.substring(1));
		String respCode = response.getString(39);
		if (!"00".equals(respCode)) {
			throw new Exception(new String(ISOUtil.hex2byte(response.getString(56)), "GBK"));
		}

		String field62 = new String(ISOUtil.hex2byte(response.getString(62))).toUpperCase();
		logger.info("密钥信息:" + field62);
		JSONObject remark = JSONObject.parseObject(channel.getRemark());
		logger.info("机构传输密钥:" + remark.getString("key"));
		byte[] tansferKey = ISOUtil.hex2byte(remark.getString("key"));
		byte[] zero = ISOUtil.hex2byte("0000000000000000");

		/** 验证主密钥 **/
		byte[] cipherTmk = ISOUtil.hex2byte(field62.substring(0, 32));
		byte[] tmkByte = Des.decrypt(tansferKey, cipherTmk);
		String checkTmk = ISOUtil.byte2hex(Des.encrypt(tmkByte, zero)).toUpperCase();
		if (checkTmk.startsWith(field62.substring(32, 38))) {
			logger.info("主密钥校验成功[" + checkTmk + "]");
		} else {
			throw new Exception("主密钥校验失败");
		}

		/** 验证磁道密钥 **/
		byte[] tekByte = ISOUtil.hex2byte(field62.substring(38, 70));
		String checkTek = ISOUtil.byte2hex(Des.encrypt(tekByte, zero)).toUpperCase();
		if (checkTek.startsWith(field62.substring(70, 76))) {
			logger.info("磁道密钥校验成功[" + checkTek + "]");
		} else {
			throw new Exception("磁道密钥校验失败");
		}

		merch.setChannelMerchno(response.getString(42));
		merch.setChannelTermno(response.getString(41));
		if (response.hasField(43)) {
			String merchName = response.getString(43);
			merchName = new String(ISOUtil.hex2byte(merchName), "GBK");
			merch.setChannelMerchName(merchName.trim());
			merchService.updateMerchInfo(merch.getId(), merch.getChannelMerchno(), merch.getChannelTermno(), merch.getChannelMerchName());
		} else {
			merchService.updateMerchInfo(merch.getId(), merch.getChannelMerchno(), merch.getChannelTermno(), null);
		}
		context.put("merch", merch);

		Date date = new Date();
		JSONObject down = new JSONObject();
		down.put("code", "00");
		down.put("msg", "下载成功");
		down.put("sn", posField51.get("DF01"));
		down.put("tmk", ISOUtil.byte2hex(tmkByte).toUpperCase());
		down.put("track", ISOUtil.byte2hex(tekByte).toUpperCase());
		down.put("time", FULL_FORMAT.format(date));
		return down;
	}

	@Override
	public JSONObject signIn(Context context, BankMerchBean merch, String refno) throws Exception {
		KaiDianBaoHandler kaiDianBaoHandler = (KaiDianBaoHandler) handler;
		BankChannelBean channel = ContextUtil.getChannelInfo(context);

		ISOMsg request = new ISOMsg();
		request.set(0, "0800");// 消息类型
		request.set(11, "000001");// 受卡方系统跟踪号
		request.set(41, merch.getChannelTermno());// 受卡机终端标识码
		request.set(42, merch.getChannelMerchno());//

		Map<String, String> posField51 = ContextUtil.getPosField51(context);
		Map<String, String> channelField46 = new HashMap<String, String>();
		channelField46.put("04", "02");// 终端类型
		channelField46.put("05", posField51.get("DF01"));// 终端序列号
		channelField46.put("08", "V0.0.5.0");// 应用程序版本号
		request.set(46, kaiDianBaoHandler.buildField46(channelField46, false).getBytes());//

		request.set(53, "2610000000000000");//
		request.set(60, "00000001004");// 00+批次号+004

		Map<String, String> channelField62 = new HashMap<String, String>();
		channelField62.put("FF16", "01");// 终端进件标识(01:支持进件的机器)
		channelField62.put("FF22", "01");// 银联分期交易开关(01:支持银联分期交易开关)
		request.set(62, kaiDianBaoHandler.buildField62(channelField62));
		request.set(63, "01 ".getBytes());//
		ISOMsg response = receiveBySend(context, request, channel, "1" + refno.substring(1));
		String respCode = response.getString(39);
		if (!"00".equals(respCode)) {
			throw new Exception(new String(ISOUtil.hex2byte(response.getString(56)), "GBK"));
		}

		String field62 = response.getString(62).toUpperCase();
		JSONObject remark = JSONObject.parseObject(merch.getRemark());
		JSONObject down = remark.getJSONObject("down");
		logger.info("主密钥明文 ==> " + down.getString("tmk"));
		byte[] tmkByte = ISOUtil.hex2byte(down.getString("tmk"));
		byte[] zero = ISOUtil.hex2byte("0000000000000000");

		byte[] tpkCipher = ISOUtil.hex2byte(field62.substring(0, 32));
		byte[] tpkByte = Des.decrypt(tmkByte, tpkCipher);
		String tpkCheck = ISOUtil.byte2hex(Des.encrypt(tpkByte, zero)).toUpperCase();
		if (tpkCheck.startsWith(field62.substring(32, 38))) {
			logger.info("工作密钥TPK校验成功[" + tpkCheck + "]");
		} else {
			throw new Exception("工作密钥TPK校验失败");
		}

		byte[] takCipher = ISOUtil.hex2byte(field62.substring(38, 70));
		byte[] takByte = Des.decrypt(tmkByte, takCipher);
		String takCheck = ISOUtil.byte2hex(Des.encrypt(takByte, zero)).toUpperCase();
		if (takCheck.startsWith(field62.substring(70, 76))) {
			logger.info("工作密钥TAK校验成功[" + takCheck + "]");
		} else {
			throw new Exception("工作密钥TAK校验失败");
		}
		logger.info("签到成功，且校验成功!");

		Date date = new Date();
		JSONObject sign = new JSONObject();
		sign.put("code", "00");
		sign.put("msg", "签到成功");
		sign.put("sn", posField51.get("DF01"));
		sign.put("tpk", ISOUtil.byte2hex(tpkByte).toUpperCase());
		sign.put("tpkcv", true);
		sign.put("tak", ISOUtil.byte2hex(takByte).toUpperCase());
		sign.put("takcv", true);
		sign.put("time", FULL_FORMAT.format(date));

		/** 判断是否需要变更批次号 **/
		if (response.getString(60).startsWith("00000001")) {
			sign.put("batchno", "000001");
		} else {
			String batchno = response.getString(60);
			sign.put("batchno", batchno.substring(2, 8));
		}
		return sign;
	}

	/**
	 * 发送交易报文给渠道
	 *
	 * @param request
	 *            发给渠道的报文
	 * @param channel
	 *            渠道信息
	 * @param typeName
	 *            报文类型
	 * @return
	 * @throws Exception
	 */
	@SuppressWarnings("unchecked")
	@Override
	public ISOMsg receiveBySend(Context context, ISOMsg request, BankChannelBean channel, String headField2) throws Exception {
		KaiDianBaoHandler kaiDianBaoHandler = (KaiDianBaoHandler) handler;
		request.setPackager(bodyPackager);
		request.setHeader(ISOUtil.hex2byte(tpdu + headField2));
		String key = kaiDianBaoHandler.getPacketKey(request);
		logger.info("转发报文[" + key + "]...");
		adaptor.send(request, 10000);
		ISOMsg response = (ISOMsg) space.in(key, 20000);
		if (response == null) {
			throw new Exception("报文接收失败，响应为空");
		} else {
			logger.info("报文接收成功");
			return response;
		}
	}

}
