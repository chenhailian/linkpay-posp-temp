package com.linkpay.channel.channel.kaidianbao.abs;

import java.text.SimpleDateFormat;

import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOUtil;

import com.linkpay.channel.abs.AbstractRedirect;
import com.linkpay.channel.channel.kaidianbao.KaiDianBaoComm;
import com.linkpay.channel.channel.kaidianbao.KaiDianBaoHandler;
import com.linkpay.channel.inter.ChannelComm;
import com.linkpay.channel.inter.Handler;
import com.linkpay.framework.crypto.Des;
import com.linkpay.term.bean.TermInfoBean;
import com.linkpay.util.MacUtil;

import com.alibaba.fastjson.JSONObject;

/**
 * 处理开店宝的渠道转发
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-9 下午4:07:45
 */
public abstract class AbstractKaiDianBao extends AbstractRedirect {

	/**
	 * 日期格式
	 */
	protected SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("MMdd");
	/**
	 * 时间格式
	 */
	protected SimpleDateFormat TIME_FORMAT = new SimpleDateFormat("HHmmss");

	@Override
	protected Handler getChannelHandler() {
		return new KaiDianBaoHandler();
	}

	@Override
	protected ChannelComm getChannelComm() {
		return new KaiDianBaoComm();
	}

	/**
	 * 验证返回的签名信息
	 */
	@Override
	protected void macValid(ISOMsg response, JSONObject sign) throws Exception {
		logger.info("验证渠道返回的签名信息");
		byte[] tak = ISOUtil.hex2byte(sign.getString("tak"));
		logger.info("工作密钥TAK ==> " + sign.getString("tak"));
		String hex = ISOUtil.byte2hex(response.pack());
		hex = hex.substring(0, hex.length() - 16);
//		logger.info("签名源数据:" + hex.toUpperCase());
		byte[] src = ISOUtil.hex2byte(hex);
		String result = ISOUtil.byte2hex(MacUtil.ecb(tak, src));
		logger.info("签名结果:" + result);
		if (result.equalsIgnoreCase(response.getString(64))) {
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
	protected void setMacValue(ISOMsg request, JSONObject sign) throws Exception {
		logger.info("计算上送给渠道的签名信息");
		byte[] tak = ISOUtil.hex2byte(sign.getString("tak"));
		logger.info("工作密钥TAK ==> " + sign.getString("tak"));
		request.set(64, "0000000000000000");
		String hex = ISOUtil.byte2hex(request.pack());
		hex = hex.substring(0, hex.length() - 16);
		logger.info("签名源数据 ==> " + hex.toUpperCase());
		byte[] src = ISOUtil.hex2byte(hex);
		String result = ISOUtil.byte2hex(MacUtil.ecb(tak, src));
		logger.info("签名结果 ==> " + result);
		request.set(64, result);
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
	protected void traceEncrypt(ISOMsg pos, ISOMsg channel, TermInfoBean term, byte[] channelTek, int index) throws Exception {
		if (!pos.hasField(index)) {
			return;
		}
		byte[] trackCipher = ISOUtil.hex2byte(pos.getString(index));
		JSONObject remark = JSONObject.parseObject(term.getRemark());
		JSONObject sign = remark.getJSONObject("sign");
		String posTek = sign.getString("tek");
		byte[] trackPlain = Des.decrypt(ISOUtil.hex2byte(posTek), trackCipher);
		byte[] res = Des.encrypt(channelTek, trackPlain);
		channel.set(index, ISOUtil.byte2hex(res));
	}
}
