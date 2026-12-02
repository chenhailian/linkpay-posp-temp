package com.linkpay.channel.channel.kaidianbao;

import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOUtil;
import org.jpos.transaction.Context;

import com.linkpay.bank.bean.BankChannelBean;
import com.linkpay.channel.abs.AbstractComm;
import com.linkpay.channel.inter.Handler;

import com.alibaba.fastjson2.JSONObject;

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
