package com.linkpay.channel.liaoyuan;

import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOUtil;
import org.jpos.transaction.Context;

import com.linkpay.bank.bean.BankChannelBean;
import com.linkpay.channel.abs.AbstractComm;
import com.linkpay.channel.inter.Handler;

/**
 * 燎原的通讯类
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-4 下午7:17:37
 */
public class LiaoYuanComm extends AbstractComm {

	@Override
	protected Handler getChannelHandler() {
		return new LiaoYuanHandler();
	}

	/**
	 * 发送交易报文给渠道
	 *
	 * @param context 交易上下文
	 * @param request 发给渠道的报文
	 * @param channel 渠道信息
	 * @param headField2 报文头的第2域信息(主密钥下载使用0开头，签到使用1开头，其它则为2开头)
	 * @return
	 * @throws Exception
	 */
	@SuppressWarnings("unchecked")
	public ISOMsg receiveBySend(Context context, ISOMsg request, BankChannelBean channel, String headField2) throws Exception {
		LiaoYuanHandler liaoYuanHandler = (LiaoYuanHandler) handler;
		request.setPackager(bodyPackager);
		request.setHeader(ISOUtil.hex2byte(tpdu + headField2));
		String key = liaoYuanHandler.getPacketKey(request);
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
