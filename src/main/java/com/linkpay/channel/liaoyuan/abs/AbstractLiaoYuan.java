package com.linkpay.channel.liaoyuan.abs;

import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOUtil;

import com.linkpay.channel.abs.AbstractRedirect;
import com.linkpay.channel.liaoyuan.LiaoYuanHandler;
import com.linkpay.channel.inter.Handler;
import com.linkpay.framework.crypto.Des;
import com.linkpay.gateway.channel.ChannelConnector;
import com.linkpay.gateway.channel.ChannelKeyManager;
import com.linkpay.gateway.channel.impl.liaoyuan.LiaoYuanConnector;
import com.linkpay.gateway.channel.impl.liaoyuan.LiaoYuanKeyManager;
import com.linkpay.gateway.codec.Iso8583Codec;
import com.linkpay.gateway.key.KeyState;
import com.linkpay.gateway.key.KeyStateCodec;
import com.linkpay.gateway.message.Message;
import com.linkpay.term.bean.TermInfoBean;
import com.linkpay.util.MacUtil;

import com.alibaba.fastjson2.JSONObject;

/**
 * 处理燎原的交易转发
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-9 下午4:08:01
 */
public abstract class AbstractLiaoYuan extends AbstractRedirect {

	/**
	 * 燎原通讯连接器
	 */
	private final LiaoYuanConnector connector = new LiaoYuanConnector();
	/**
	 * 燎原密钥管理器（注入连接器）
	 */
	private final ChannelKeyManager keyManager = new LiaoYuanKeyManager(connector);
	/**
	 * 燎原报文处理器（缓存唯一实例，避免重复构造）
	 */
	protected final LiaoYuanHandler handler = new LiaoYuanHandler();
	/**
	 * 8583 编解码器（用于 MAC 计算时的报文序列化）
	 */
	private final Iso8583Codec codec = new Iso8583Codec(handler.getBodyPackager());

	@Override
	protected Handler getChannelHandler() {
		return handler;
	}

	@Override
	protected ChannelKeyManager getChannelKeyManager() {
		return keyManager;
	}

	@Override
	protected ChannelConnector getChannelConnector() {
		return connector;
	}

	/**
	 * 验证返回的签名信息
	 */
	@Override
	protected void macValid(Message response, KeyState sign) throws Exception {
		logger.info("验证渠道返回的签名信息");
		byte[] tak = ISOUtil.hex2byte(sign.getTak());
		logger.info("工作密钥TAK ==> " + sign.getTak());
		String hex = ISOUtil.byte2hex(codec.encode(response));
		hex = hex.substring(0, hex.length() - 16);
		logger.info("签名源数据:" + hex.toUpperCase());
		byte[] src = ISOUtil.hex2byte(hex);
		String result = ISOUtil.byte2hex(MacUtil.ecb(tak, src));
		logger.info("签名结果:" + result);
		if (result.equalsIgnoreCase(response.getField(64))) {
			logger.info("渠道签名验证通过");
		} else {
			logger.error("渠道签名验证失败");
		}
	}

	/**
	 * 计算上送的签名信息
	 *
	 * @param request
	 * @param sign
	 * @throws Exception
	 */
	protected void setMacValue(Message request, KeyState sign) throws Exception {
		logger.info("计算上送给渠道的签名信息");
		byte[] tak = ISOUtil.hex2byte(sign.getTak());
		logger.info("工作密钥TAK ==> " + sign.getTak());
		request.setField(64, "0000000000000000");
		String hex = ISOUtil.byte2hex(codec.encode(request));
		hex = hex.substring(0, hex.length() - 16);
		logger.info("签名源数据 ==> " + hex.toUpperCase());
		byte[] src = ISOUtil.hex2byte(hex);
		String result = ISOUtil.byte2hex(MacUtil.ecb(tak, src));
		logger.info("签名结果 ==> " + result);
		request.setField(64, result);
	}

	/**
	 * 对磁道数据进行转加密
	 *
	 * @param pos
	 * @param channel
	 * @param term
	 * @param tek
	 * @param index
	 * @throws Exception
	 */
	protected void traceEncrypt(ISOMsg pos, Message channel, TermInfoBean term, byte[] channelTek, int index) throws Exception {
		if (!pos.hasField(index)) {
			return;
		}
		byte[] trackCipher = ISOUtil.hex2byte(pos.getString(index));
		KeyState keyState = KeyStateCodec.decode(JSONObject.parseObject(term.getRemark()));
		String posTek = keyState.getTek();
		byte[] trackPlain = Des.decrypt(ISOUtil.hex2byte(posTek), trackCipher);
		byte[] res = Des.encrypt(channelTek, trackPlain);
		channel.setField(index, ISOUtil.byte2hex(res));
	}

}
