package com.linkpay.channel.cashup.abs;

import org.jpos.transaction.Context;

import com.linkpay.bank.bean.BankChannelBean;
import com.linkpay.bank.bean.BankMerchBean;
import com.linkpay.bank.bean.BankTransBean;
import com.linkpay.channel.abs.AbstractRedirect;
import com.linkpay.channel.cashup.CashupHandler;
import com.linkpay.channel.inter.Handler;
import com.linkpay.context.TxnContext;
import com.linkpay.gateway.channel.ChannelConnector;
import com.linkpay.gateway.channel.ChannelKeyManager;
import com.linkpay.gateway.channel.impl.cashup.CashupConnector;
import com.linkpay.gateway.channel.impl.cashup.CashupKeyManager;
import com.linkpay.gateway.key.KeyState;
import com.linkpay.gateway.message.Message;
import com.linkpay.term.bean.TermInfoBean;
import com.linkpay.type.Type;

/**
 * cashup（Cashlez CDCP）渠道交易转发基类。
 *
 * <p>
 * 继承 {@link AbstractRedirect} 复用其「商户/密钥/流水号」等协议无关编排，
 * 并<b>覆写 {@link #executeTransaction}</b> 走 HTTP/JSON 的「构建 JSON 请求 → 发送 → 解析」路径，
 * 取代默认的 8583 逻辑。MAC 校验对 cashup 无对应（鉴权由 JWT 承载），故 {@link #macValid} 为空实现。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public abstract class AbstractCashup extends AbstractRedirect {

	private final CashupConnector connector = new CashupConnector();
	private final ChannelKeyManager keyManager = new CashupKeyManager(connector);
	protected final CashupHandler handler = new CashupHandler();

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

	@Override
	protected void macValid(Message response, KeyState sign) throws Exception {
		// cashup 由 JWT 鉴权承载安全性，交易报文本身无 8583 MAC，无需校验
	}

	@Override
	protected void buildByContext(Context context, KeyState sign, Message request, BankMerchBean merch, TermInfoBean term) throws Exception {
		// cashup 覆写 executeTransaction 走 JSON 路径，不使用 8583 的 buildByContext
	}

	/**
	 * cashup 的沟通连接器（暴露给子类直接发 HTTP JSON）。
	 */
	protected CashupConnector cashupConnector() {
		return connector;
	}

	/**
	 * 获取当前交易的渠道基础 URL。
	 */
	protected String baseUrl(Context context) {
		BankChannelBean channel = TxnContext.of(context).channelInfo();
		return channel.getUrlRequest();
	}

	/**
	 * 覆写交易转发：cashup 走 HTTP/JSON，不复用 8583 逻辑。
	 */
	@Override
	protected Message executeTransaction(Context context, Type type, String refno,
			BankTransBean trans, BankChannelBean channel, BankMerchBean merch,
			TermInfoBean term, KeyState sign) throws Exception {
		return executeJsonTransaction(context, type, refno, trans, channel, merch, term, sign);
	}

	/**
	 * 执行 cashup 的 JSON 交易（模板方法，由具体交易子类实现）。
	 */
	protected abstract Message executeJsonTransaction(Context context, Type type, String refno,
			BankTransBean trans, BankChannelBean channel, BankMerchBean merch,
			TermInfoBean term, KeyState sign) throws Exception;
}
