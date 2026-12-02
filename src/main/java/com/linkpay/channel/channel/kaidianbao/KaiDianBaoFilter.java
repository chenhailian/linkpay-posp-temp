package com.linkpay.channel.channel.kaidianbao;

import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOUtil;

import com.linkpay.channel.filter.AbstractChannelFilter;
import com.linkpay.channel.inter.Handler;
import com.linkpay.framework.util.StrUtil;

/**
 * 与开店宝通讯的日志打印
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-3 下午12:54:37
 */
public class KaiDianBaoFilter extends AbstractChannelFilter {

	@Override
	public Handler getHandler() {
		return new KaiDianBaoHandler();
	}

	/**
	 * 判断是否属于心跳包
	 *
	 * @param msg
	 * @return
	 */
	@Override
	protected boolean isHeartBeat(ISOMsg msg) {
		byte[] header = msg.getHeader();
		String value = ISOUtil.byte2hex(header);
		String key = value.substring(10);
		if (!"000000000000".equals(key)) {
			return false;
		}
		String msgType = msg.getString(0);
		if (!msgType.equals("0800") && !msgType.equals("0810")) {
			return false;
		}
		return true;
	}

	@Override
	protected String typeMemo(ISOMsg msg) {
		String field0 = msg.getString(0);
		String field3 = msg.getString(3);
		String field25 = msg.getString(25);

		/** 初始化60域信息 **/
		String field60 = msg.getString(60);
		String field60_1 = "";
		String field60_3 = "";
		if (!StrUtil.isEmpty(field60)) {
			if (field60.length() >= 11) {
				field60_1 = field60.substring(0, 2);
				field60_3 = field60.substring(8, 11);
			} else {
				if (field60.length() >= 8) {
					field60_1 = field60.substring(0, 2);
				}
			}
		}
		if ("0200".equals(field0) || "0210".equals(field0)) {
			if ("000000".equals(field3)) {// 刷卡消费
				if ("00".equals(field25) && "22".equals(field60_1)) {
					return "消费";
				}
			}
		} else if ("0300".equals(field0) || "0310".equals(field0)) {
			if ("801002".equals(field3)) {// 聚合支付消查询
				return "扫码查询";
			}
		} else if ("0600".equals(field0) || "0610".equals(field0)) {
			if ("801001".equals(field3) && "69".equals(field25)) {// 聚合支付消费
				return "上送支付码";
			} else if ("802001".equals(field3) && "68".equals(field25)) {// 聚合支付消费
				return "二维码下载";
			}
		} else if ("0800".equals(field0) || "0810".equals(field0)) {// 管理类的交易
			if ("004".equals(field60_3)) {
				return "签到";

			} else if ("410".equals(field60_3)) {
				return "主密钥下载";
			}
		} else if ("0920".equals(field0) || "0930".equals(field0)) {// 电子签名上送
			if ("07".equals(field60_1)) {
				return "电子签名上送";
			}
		}
		return "未知";
	}

	@Override
	protected String parseSubField(int index, String field0, String field60, String value) {
		try {
			KaiDianBaoHandler kaiDianBaoHandler = (KaiDianBaoHandler)handler;
			if (index == 37) {// 参考号
				return kaiDianBaoHandler.parseCommonValue(value);
			} else if (index == 46) {// POS终端信息
				return kaiDianBaoHandler.parseField46(value);
			} else if (index == 48) {// 扫码的交易信息
				if (value.startsWith("C")) {
					return kaiDianBaoHandler.parseField48(value);
				}
			} else if (index == 56) {// 失败原因
				return kaiDianBaoHandler.parseField56(value);
			} else if (index == 62) {// 定位信息
				if (value.startsWith("FF")) {
					return kaiDianBaoHandler.parseField62(value);
				}
			}
			return "";
		} catch (Exception e) {
			logger.error("第[" + index + "]域的子域解析失败", e);
			return "";
		}
	}
}
