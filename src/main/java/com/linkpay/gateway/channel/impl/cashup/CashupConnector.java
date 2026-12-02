package com.linkpay.gateway.channel.impl.cashup;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jpos.transaction.Context;

import com.alibaba.fastjson2.JSONObject;
import com.linkpay.bank.bean.BankChannelBean;
import com.linkpay.framework.http.YzyuePost;
import com.linkpay.gateway.channel.ChannelConnector;
import com.linkpay.gateway.message.Message;

/**
 * cashup（Cashlez CDCP）渠道的通讯连接器（SPI 实现）。
 *
 * <p>
 * cashup 采用 <b>HTTP + JSON</b> 协议，用 JWT Token 做 {@code Authorization} 头鉴权，
 * 与 8583 的 jpos 连接器完全不同。本类封装「HTTPS POST + JSON body + JWT header」，
 * 并通过专有方法 {@link #post(String, JSONObject, String)} 供密钥管理与交易实现直接调用。
 * </p>
 *
 * <p>
 * 通用 {@link #send(Context, Message, BankChannelBean, String)} 为满足 {@link ChannelConnector}
 * 接口统一性而保留，cashup 交易不走该通用路径（其请求 body/path 均为渠道私有语义）。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public class CashupConnector implements ChannelConnector {

	private static final Log logger = LogFactory.getLog(CashupConnector.class);

	@Override
	public Message send(Context context, Message request, BankChannelBean channel, String key) throws Exception {
		// cashup 通过 post() 专有方法发送，不使用通用 send 路径
		throw new UnsupportedOperationException("cashup 渠道请使用 post(path, body, token) 发送");
	}

	/**
	 * 发送 HTTP POST 请求并返回 JSON 响应。
	 *
	 * @param url 完整的请求 URL
	 * @param body 请求体（JSON）
	 * @param token JWT 令牌（作为 Authorization 头，可为 null）
	 * @return 响应 JSON 对象
	 * @throws Exception 通讯失败或响应非 JSON
	 */
	public JSONObject post(String url, JSONObject body, String token) throws Exception {
		Map<String, String> head = new HashMap<String, String>();
		head.put("Content-Type", "application/json");
		if (token != null && !token.isEmpty()) {
			head.put("Authorization", token);
		}
		String resp = YzyuePost.receiveBySend(logger, url, head, body.toJSONString(), StandardCharsets.UTF_8);
		return JSONObject.parseObject(resp);
	}
}
