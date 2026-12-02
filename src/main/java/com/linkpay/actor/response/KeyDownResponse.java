package com.linkpay.actor.response;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOUtil;
import org.jpos.security.Util;
import org.jpos.transaction.Context;

import com.linkpay.actor.ResponseActor;
import com.linkpay.channel.abs.ResponseEntity;
import com.linkpay.framework.crypto.Des;
import com.linkpay.framework.util.RandomUtil;
import com.linkpay.framework.util.StrUtil;
import com.linkpay.system.service.ParamService;
import com.linkpay.term.bean.TermInfoBean;
import com.linkpay.util.ContextUtil;

import com.alibaba.fastjson.JSONObject;

/**
 * 主密钥下载
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-3 下午6:14:25
 */
public class KeyDownResponse extends ResponseActor {

	/**
	 * 系统参数的业务处理层
	 */
	private ParamService paramService = new ParamService(logger);

	@Override
	protected void processMessage(Context context, ISOMsg response, ResponseEntity entity) throws Exception {
		String respCode = response.getString(39);
		Map<String, String> param = ContextUtil.getPosField51(context);
		if ("00".equals(respCode)) {// 如果终端信息验证通过，则返回主密钥信息
			TermInfoBean term = ContextUtil.getPlatformTerm(context);
			downTmk(response, term, param);
		} else if ("97".equals(respCode)) {// 如果终端不存在，则提示用户进行注册
			promptUserRegister(response, param);
		}
	}

	/**
	 * 下载终端主密钥
	 *
	 * @param response
	 * @param term
	 * @param param
	 * @throws Exception
	 */
	private void downTmk(ISOMsg response, TermInfoBean term, Map<String, String> param) throws Exception {
		/** 设置平台商户号和平台商户名称 **/
		String field57 = term.getMerchno() + "|" + term.getMerchName();
		response.set("57", field57.getBytes(StandardCharsets.UTF_8));

		response.set(41, term.getTermno());
		response.set(42, term.getMerchno());

		/** 重置51域，去掉DF20 **/
		param.remove("DF20");
		response.set(51, posHandler.buildField51(param));

		/** 设置62域的主密钥信息 **/
		String tmkKey = RandomUtil.getDesKey(32);
		byte[] keyByte = ISOUtil.hex2byte(tmkKey);
		Util.adjustDESParity(keyByte);
		tmkKey = ISOUtil.byte2hex(keyByte);
//		logger.info("生成随机的主密钥明文 ==> " + tmkKey);
		String transferKey = paramService.getStringByCode("POSP_HOST_TRANSFER_KEY");
//		logger.info("传输密钥:" + transferKey);

		byte[] transferKeyByte = ISOUtil.hex2byte(transferKey);
		byte[] cipher = Des.encrypt(transferKeyByte, keyByte);
//		logger.info("加密主密钥结果:" + ISOUtil.byte2hex(cipher));

		byte[] zero = ISOUtil.hex2byte("00000000000000000000000000000000");
		byte[] check = Des.encrypt(keyByte, zero);
//		logger.info("checkValue:" + ISOUtil.byte2hex(check));
		StringBuffer sb = new StringBuffer();
		sb.append(ISOUtil.byte2hex(cipher));
		sb.append(ISOUtil.byte2hex(check).substring(0, 8));
		response.set(62, sb.toString());

		/** 设置终端主密钥信息 **/
		Date date = new Date();
		JSONObject down = new JSONObject();
		down.put("code", "00");
		down.put("msg", "KEY DOWNLOAD SUCCESSFUL");
		down.put("sn", param.get("DF01"));
		down.put("tmk", tmkKey);
		down.put("time", FULL_FORMAT.format(date));
		JSONObject obj = null;
		if (StrUtil.isEmpty(term.getRemark())) {
			obj = new JSONObject();
		} else {
			obj = JSONObject.parseObject(term.getRemark());
		}
		obj.put("down", down);
		termService.updateRemark(term.getId(), obj);
	}

	/**
	 * 主密钥下载如果找不到终端信息，则提示用户注册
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
