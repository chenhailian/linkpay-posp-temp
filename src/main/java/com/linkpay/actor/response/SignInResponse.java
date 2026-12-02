package com.linkpay.actor.response;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

import com.linkpay.framework.util.Config;
import com.linkpay.trans.ServiceFeeStatusEnum;
import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOUtil;
import org.jpos.transaction.Context;

import com.linkpay.actor.ResponseActor;
import com.linkpay.channel.abs.ResponseEntity;
import com.linkpay.framework.crypto.Des;
import com.linkpay.framework.util.I18nUtil;
import com.linkpay.framework.util.RandomUtil;
import com.linkpay.framework.util.StrUtil;
import com.linkpay.system.service.ParamService;
import com.linkpay.term.bean.TermInfoBean;
import com.linkpay.util.ContextUtil;

import com.alibaba.fastjson.JSONObject;

/**
 * POS签到
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-3 下午8:49:20
 */
public class SignInResponse extends ResponseActor {

	/**
	 * 系统参数的业务处理层
	 */
	private ParamService paramService = new ParamService(logger);

	@Override
	protected void processMessage(Context context, ISOMsg response, ResponseEntity entity) throws Exception {
		String respCode = response.getString(39);
		if ("97".equals(respCode)) {// 如果终端不存在，则提示用户进行注册
			Map<String, String> param = ContextUtil.getPosField51(context);
			promptUserRegister(response, param);
			return;
		} else {
			if (!"00".equals(respCode)) {
				return;
			}
		}

		/** 设置平台商户号和平台商户名称 **/
		TermInfoBean term = ContextUtil.getPlatformTerm(context);
		String field57 = term.getMerchno() + "|" + term.getMerchName();
		response.set("57", field57.getBytes(StandardCharsets.UTF_8));
		if (StrUtil.isEmpty(term.getRemark())) {
			response.set("39", "ZZ");
			setRespMsg(response, I18nUtil.getMessage("terminal.download.key.first"));
			return;
		}
		JSONObject remark = JSONObject.parseObject(term.getRemark());
		if (!remark.containsKey("down")) {
			response.set("39", "ZZ");
			setRespMsg(response, I18nUtil.getMessage("terminal.download.key.first"));
			return;
		}
		JSONObject down = remark.getJSONObject("down");
		if (!"00".equals(down.getString("code")) || StrUtil.isEmpty(down.getString("tmk"))) {
			response.set("39", "ZZ");
			setRespMsg(response, I18nUtil.getMessage("terminal.redownload.key"));
			return;
		}

		/** 重置51域，强制显示信息管理菜单 **/
		Map<String, String> param = ContextUtil.getPosField51(context);
		param.remove("DF20");
		param.put("DF06", "1");// 签到下发,其他报文请求带上送签到下发的参数
		param.put("DF23", "1");// 1-有信息管理菜单
		response.set(51, posHandler.buildField51(param));

		/** 生成工作密钥 **/
		StringBuffer sb = new StringBuffer();
		byte[] zero = ISOUtil.hex2byte("0000000000000000");
		byte[] tmkByte = ISOUtil.hex2byte(down.getString("tmk"));
		String tpk = RandomUtil.getDesKey(32);
//		logger.info("生成随机的工作密钥TPK明文 ==> " + tpk);
		byte[] tpkByte = ISOUtil.hex2byte(tpk);
		byte[] tpkCipher = Des.encrypt(tmkByte, tpkByte);
		byte[] tpkcv = Des.encrypt(tpkByte, zero);
		sb.append(ISOUtil.byte2hex(tpkCipher));
		sb.append(ISOUtil.byte2hex(tpkcv).substring(0, 8));

		String tak = RandomUtil.getDesKey(16);
//		logger.info("生成随机的工作密钥TAK明文 ==> " + tak);
		byte[] takByte = ISOUtil.hex2byte(tak);
		byte[] takCipher = Des.encrypt(tmkByte, takByte);
		byte[] takcv = Des.encrypt(takByte, zero);
		sb.append(ISOUtil.byte2hex(takCipher));
		sb.append("0000000000000000");
		sb.append(ISOUtil.byte2hex(takcv).substring(0, 8));

		String tek = RandomUtil.getDesKey(32);
//		logger.info("生成随机的工作密钥TEK明文 ==> " + tek);
		byte[] tekByte = ISOUtil.hex2byte(tek);
		byte[] tekCipher = Des.encrypt(tmkByte, tekByte);
		byte[] tekcv = Des.encrypt(tekByte, zero);
		sb.append(ISOUtil.byte2hex(tekCipher));
		sb.append(ISOUtil.byte2hex(tekcv).substring(0, 8));
		response.set(62, sb.toString());

		/** 设置服务费 **/
		if(Config.chkIfServiceFeeEnable()){
			if (term.getFeeStatus() == ServiceFeeStatusEnum.PENDING.getCode()) {// 需要缴纳服务费
				BigDecimal fee = term.getFee().multiply(BigDecimal.valueOf(100)).setScale(0, BigDecimal.ROUND_UP);
				String amount = "000000000000" + fee.longValue();
				response.set(4, amount.substring(amount.length() - 12));
			}
		}


		/** 设置签到信息 **/
		Date date = new Date();
		JSONObject sign = new JSONObject();
		sign.put("code", "00");
		sign.put("msg", "LOGIN SUCCESSFUL");
		sign.put("sn", param.get("DF01"));
		sign.put("tpk", tpk);
		sign.put("tpkcv", true);
		sign.put("tak", tak);
		sign.put("takcv", true);
		sign.put("tek", tek);
		sign.put("tekcv", true);
		sign.put("time", FULL_FORMAT.format(date));
		remark.put("sign", sign);
		termService.updateRemark(term.getId(), remark);
	}

	/**
	 * 签到如果找不到终端信息，则提示用户注册
	 *
	 * @param response
	 * @param param
	 * @throws Exception
	 */
	private void promptUserRegister(ISOMsg response, Map<String, String> param) throws Exception {

		String regMode = paramService.getStringByCode("REG_MODE");
		String qrcodeContent = null;
		String qrcodeUrl = null;
		String qrcodeTitle = null;
		if("1".equals(regMode)){// APP MODE
			/** 初始化二维码的提示内容 **/
			qrcodeContent = paramService.getStringByCode("REG_APP_CONTEXT");
			/** 初始化二维码的跳转链接 **/
			qrcodeUrl = paramService.getStringByCode("REG_APP_URL");
			qrcodeTitle = paramService.getStringByCode("REG_APP_TITLE");

		} else {// 2: H5 MODE
			/** 初始化二维码的提示内容 **/
			qrcodeContent = paramService.getStringByCode("REG_H5_CONTEXT");
			/** 初始化二维码的跳转链接 **/
			qrcodeUrl = paramService.getStringByCode("REG_H5_URL");
			qrcodeTitle = paramService.getStringByCode("REG_H5_TITLE");
		}
		/** 初始化二维码的提示内容 **/
		logger.info("查询到提示注册的内容 ==> " + qrcodeContent);
		if(StrUtil.isEmpty(qrcodeContent)){
			qrcodeContent = qrcodeContent.replace("[DF01]", param.get("DF01"));
			qrcodeContent = qrcodeContent.replace("[DF02]", param.get("DF02"));
		}


		/** 初始化二维码的跳转链接 **/
		logger.info("查询到提示注册的二维码链接 ==> " + qrcodeUrl);
		if(StrUtil.isEmpty(qrcodeUrl)){
			qrcodeUrl = qrcodeUrl.replace("[DF01]", encrypt(param.get("DF01")));
			qrcodeUrl = qrcodeUrl.replace("[DF02]", encrypt(param.get("DF02")));
		}

		/** 初始化二维码的提示标题 **/
		response.set(39, "LG");
		param.put("DF20", "1");// 0-非强制（允许进入主界面）,1-强制退出登录界面
		param.put("DF21", qrcodeUrl);
		param.put("DF22", qrcodeTitle);
		param.put("DF24", qrcodeContent);
		response.set(51, posHandler.buildField51(param));
	}

}
