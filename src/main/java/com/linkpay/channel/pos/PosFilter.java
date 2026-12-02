package com.linkpay.channel.pos;

import com.linkpay.type.Type;
import com.linkpay.type.TypeFactory;
import com.linkpay.type.TxnTypeMatch;
import com.linkpay.type.TxnTypeMatcher;
import org.jpos.iso.ISOChannel;
import org.jpos.iso.ISOMsg;
import org.jpos.iso.packager.GenericPackager;
import org.jpos.util.LogEvent;

import com.linkpay.channel.filter.AbstractFilter;
import com.linkpay.channel.inter.Handler;
import com.linkpay.framework.util.I18nUtil;

/**
 * POS请求的日志打印
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-3 下午12:54:37
 */
public class PosFilter extends AbstractFilter {

	@Override
	public ISOMsg filter(ISOChannel channel, ISOMsg msg, LogEvent evt) throws VetoException {
		Type type = TypeFactory.query(msg);
		dump(msg, null, type.getName());
		return msg;
	}

	@Override
	public Handler getHandler() {
		return new PosHandler();
	}

	@Override
	protected String incoming() {
		return "Request";
	}

	@Override
	protected String outgoing() {
		return "Response";
	}

	@Override
	public GenericPackager getHeadPackager() {
		return handler.getHeadPackager();
	}

	@Override
	protected String typeMemo(ISOMsg msg) {
		TxnTypeMatch match = TxnTypeMatcher.match(msg);
		return I18nUtil.getMessage(match.getEffectiveI18nKey());
	}

	@Override
	protected String parseSubField(int index, String field0, String field60, String value) {
		try {
			PosHandler posHandler = (PosHandler)handler;
			if (index == 37) {// 参考号
				return posHandler.parseCommonValue(value);
			} else if (index == 43) {// 商户名称
				return posHandler.parseField43(value);
			} else if (index == 46) {// 终端或网址信息
				/*************************************************************************************************
				 * 0900/0910为电子小票接口。电子小票响应的时候会返回小票链接（即46域信息）<br/>
				 * 1900/1910为商户管理接口。商户管理响应的时候会返回商户管理的链接（即46域信息）<br/>
				 * 签到和消费的时候，均会使用46域的A2子域上送终端信息<br/>
				 *************************************************************************************************/
				if ("0910".equals(field0) || "1910".equals(field0)) {// 电子小票
					return posHandler.parseCommonValue(value);
				} else {
					/*
					 * if (value.startsWith("3431")) { value = new
					 * String(ISOUtil.hex2byte(value)); return
					 * posHandler.parseField46(value); } else //TODO
					 * 暂时不考虑该情况，后续碰到再处理.
					 */
					if (value.startsWith("4132")) {// 即A2标签打头的时候才处理。
						return posHandler.parseField46(value);
					} else {
						return posHandler.parseCommonValue(value);
					}
				}
			} else if (index == 51) {// 交易的相关信息(包括POS机的SN号，交易的订单号等)
				return posHandler.parseField51(value);
			} else if (index == 56) {// 交易失败的中文说明
				return posHandler.parseField56(value);
			} else if (index == 57) {// 商户信息(商户号|商户名称)
				//return posHandler.parseField57(value);
			} else if (index == 62) {
				if ("0810".equals(field0)) {//签到和主密钥下载的时候，返回密钥信息
					return "";
				} else if ("0210".equals(field0)) {//消费的时候会返回该域，但是内容未知
					return "";
				} else if ("0900".equals(field0) || "0910".equals(field0)) {// 电子小票的时候，不会涉及到该域
					return "";
				} else if ("0920".equals(field0) || "0930".equals(field0)) {// 电子签名的时候，用于上送签名数据。
					return "";
				} else {// 交易的时候，上送定位信息(直接使用|分割基站定位的4个参数)
					return posHandler.parseCommonValue(value);
				}
			}
			return "";
		} catch (Exception e) {
			logger.error("第[" + index + "]域的子域解析失败", e);
			return "";
		}
	}

}
