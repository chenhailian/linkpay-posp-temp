package com.linkpay.channel.abs;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOUtil;
import org.jpos.transaction.Context;

import com.alibaba.fastjson.JSONObject;
import com.linkpay.bank.bean.BankChannelBean;
import com.linkpay.bank.bean.BankMerchBean;
import com.linkpay.bank.bean.BankTransBean;
import com.linkpay.channel.response.SaleResponseEntity;
import com.linkpay.channel.response.VoidResponseEntity;
import com.linkpay.framework.http.YzyuePost;
import com.linkpay.framework.util.StrUtil;
import com.linkpay.term.bean.TermInfoBean;
import com.linkpay.type.Type;
import com.linkpay.util.ContextUtil;

/**
 * HTTP渠道的抽象基类
 * 负责将8583协议转换为HTTP JSON格式，并将HTTP响应转换回8583格式
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2025-12-27
 */
public abstract class AbstractHttpRedirect extends AbstractRedirect {

	/**
	 * 标识当前渠道使用HTTP协议
	 */
	@Override
	protected boolean isHttpProtocol() {
		return true;
	}

	/**
	 * 8583协议的buildByContext不需要在HTTP渠道中实现
	 * HTTP渠道应该实现executeHttpTransaction方法
	 */
	@Override
	protected void buildByContext(Context context, JSONObject sign, ISOMsg request,
			BankMerchBean merch, TermInfoBean term) throws Exception {
		// HTTP渠道不需要构建8583请求报文
		// 实际的请求构建在executeHttpTransaction中进行
	}

	/**
	 * HTTP渠道不需要MAC验证（使用其他安全机制如RSA签名）
	 */
	@Override
	protected void macValid(ISOMsg response, JSONObject sign) throws Exception {
		// HTTP渠道不使用8583的MAC验证
		// 各个渠道可以在executeHttpTransaction中实现自己的安全验证
	}

	/**
	 * 将ResponseEntity转换为8583格式的ISOMsg
	 * 提供默认实现，子类可以根据需要重写
	 */
	@Override
	protected ISOMsg convertResponseEntityToISOMsg(ResponseEntity entity, Type type, BankTransBean trans, BankMerchBean merch) throws Exception {
		ISOMsg response = new ISOMsg();
		response.setPackager(handler.getBodyPackager());

		// 设置消息类型（响应类型）
		String mti = type.getCode().substring(0, 2) + "10";
		response.set(0, mti);

		// 设置响应码（39域）
		String respCode = entity.getRespCode();
		if (StrUtil.isEmpty(respCode)) {
			respCode = "96"; // 系统错误
		}
		response.set(39, respCode);

		// 设置响应消息（56域）- 转换为HEX编码
//		if (!StrUtil.isEmpty(entity.getMessage())) {
//			String messageHex = ISOUtil.byte2hex(entity.getMessage().getBytes(StandardCharsets.UTF_8));
//			response.set(56, messageHex);
//		}

		return response;
	}

	/**
	 * 发送HTTP请求的通用方法
	 *
	 * @param context 上下文
	 * @param apiPath API路径
	 * @param requestBody 请求体
	 * @param token 认证token
	 * @param hitFrom 请求标识
	 * @return HTTP响应的JSON对象
	 * @throws Exception
	 */
	protected JSONObject sendHttpRequest(Context context, String apiPath, JSONObject requestBody,
			String token, String hitFrom) throws Exception {

		BankChannelBean channel = ContextUtil.getChannelInfo(context);
		String baseUrl = buildBaseUrl(channel.getUrlRequest());
		String url = baseUrl + apiPath;

		// 设置请求头
		Map<String, String> headers = new HashMap<>();
		headers.put("Content-Type", "application/json");
		if (!StrUtil.isEmpty(token)) {
			headers.put("Authorization", "Bearer " + token);
		}
		if (!StrUtil.isEmpty(hitFrom)) {
			headers.put("Hit-From", hitFrom);
		}

		logger.info("发送HTTP请求: " + url);
		logger.info("请求体: " + requestBody.toJSONString());

		// 发送HTTP请求
		String responseStr = YzyuePost.receiveBySend(logger, url, headers,
				requestBody.toJSONString(), StandardCharsets.UTF_8);

		logger.info("HTTP响应: " + responseStr);

		JSONObject result = JSONObject.parseObject(responseStr);
		return result;
	}

	/**
	 * 构建完整的URL
	 *
	 * @param hostUrl 主机地址
	 * @return 完整URL
	 */
	protected String buildBaseUrl(String hostUrl) {
		if (StrUtil.isEmpty(hostUrl)) {
			throw new RuntimeException("无法获取 host url 配置");
		}

		// 如果 host 已经包含协议，直接使用
		String baseUrl;
		if (hostUrl.startsWith("http://") || hostUrl.startsWith("https://")) {
			baseUrl = hostUrl;
		} else {
			// 否则默认添加 https://
			baseUrl = "https://" + hostUrl;
		}

		return baseUrl;
	}

	/**
	 * 从商户备注中获取token
	 *
	 * @param context 上下文
	 * @return token
	 * @throws Exception
	 */
	protected String getToken(Context context) throws Exception {
		BankMerchBean merch = ContextUtil.getChannelMerch(context);
		JSONObject merchRemark = JSONObject.parseObject(merch.getRemark());
		JSONObject down = merchRemark.getJSONObject("down");

		if (down == null || !down.containsKey("token")) {
			throw new Exception("Token不存在，请先执行DownKey");
		}

		return down.getString("token");
	}

	/**
	 * 从商户备注中获取hitfrom
	 *
	 * @param context 上下文
	 * @return hitfrom
	 * @throws Exception
	 */
	protected String getHitfrom(Context context) throws Exception {
		BankMerchBean merch = ContextUtil.getChannelMerch(context);
		JSONObject merchRemark = JSONObject.parseObject(merch.getRemark());
		JSONObject down = merchRemark.getJSONObject("down");

		if (down == null || !down.containsKey("hitfrom")) {
			throw new Exception("Hitfrom不存在，请先执行DownKey");
		}

		return down.getString("hitfrom");
	}

	/**
	 * 从商户备注中获取工作密钥
	 *
	 * @param context 上下文
	 * @param merch 商户信息
	 * @return 工作密钥JSON对象
	 * @throws Exception
	 */
	protected JSONObject getWorkKeys(Context context, BankMerchBean merch) throws Exception {
		JSONObject merchRemark = JSONObject.parseObject(merch.getRemark());
		JSONObject sign = merchRemark.getJSONObject("sign");

		if (sign == null) {
			throw new Exception("工作密钥不存在，请先执行SignIn");
		}

		return sign;
	}
}
