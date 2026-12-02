package com.linkpay.channel.cashup;

import org.jpos.iso.ISOMsg;
import org.jpos.iso.packager.GenericPackager;

import com.linkpay.channel.inter.Handler;

/**
 * cashup（Cashlez CDCP）渠道处理器。
 *
 * <p>
 * cashup 为 HTTP/JSON 渠道，不涉及 jpos 的 TPDU / 报文解析器 / 报文头匹配等 8583 概念，
 * 因此 {@link Handler} 接口中与 8583 相关的方法均返回 null（或不可用）。
 * 本类仅在渠道抽象层占位以保持类型一致，实际交易由 cashup 的 JSON 逻辑处理。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public class CashupHandler implements Handler {

	@Override
	public String getAppCode() {
		return "CASHUP";
	}

	@Override
	public String getName() {
		return "cashup";
	}

	@Override
	public String getTpdu() {
		return null;
	}

	@Override
	public GenericPackager getHeadPackager() {
		return null;
	}

	@Override
	public GenericPackager getBodyPackager() {
		return null;
	}

	@Override
	public String getPacketKey(ISOMsg msg) {
		return null;
	}
}
