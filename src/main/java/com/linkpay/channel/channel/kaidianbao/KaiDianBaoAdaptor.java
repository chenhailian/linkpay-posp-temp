package com.linkpay.channel.channel.kaidianbao;

import java.util.HashMap;
import java.util.Map;

import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOUtil;
import org.jpos.iso.packager.GenericPackager;

import com.linkpay.channel.abs.AbstractAdaptor;
import com.linkpay.channel.inter.Handler;

/**
 * 自定义开店宝的通讯类
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-10-21 下午3:09:52
 */
public class KaiDianBaoAdaptor extends AbstractAdaptor {

	@Override
	public Handler getHandler() {
		return new KaiDianBaoHandler();
	}

	@Override
	protected ISOMsg buildMessage() throws Exception {
		KaiDianBaoHandler kaiDianBaoHandler = (KaiDianBaoHandler) handler;
		ISOMsg request = new ISOMsg();
		request.set(0, "0800");
		request.set(11, "000001");
		request.set(41, "00000000");
		request.set(42, "000000000000000");//

		Map<String, String> param = new HashMap<String, String>();
		param.put("DF01", "000000000000");
		param.put("DF02", "000000000000");
		param.put("DF20", "0");// 补充认证标识(0-可选认证,1-强制认证)
		request.set(46, kaiDianBaoHandler.buildField46(param, false));

		request.set(60, "00000001410");// 00+批次号+410
		request.set(62, "000000000000".getBytes());//
		return request;
	}

	@Override
	protected byte[] getMessageHeader() throws Exception {
		return ISOUtil.hex2byte(handler.getTpdu() + "000000000000");
	}

	@Override
	protected GenericPackager getMessagePackage() throws Exception {
		return handler.getBodyPackager();
	}
}
