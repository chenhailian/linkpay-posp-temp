package com.linkpay.gateway.channel.impl.cashup;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.linkpay.channel.cashup.impl.CashupReversal;
import com.linkpay.channel.cashup.impl.CashupSale;
import com.linkpay.channel.cashup.impl.CashupVoid;
import com.linkpay.channel.inter.ChannelRedirect;
import com.linkpay.gateway.channel.Channel;
import com.linkpay.gateway.channel.ChannelConnector;
import com.linkpay.gateway.channel.ChannelKeyManager;
import com.linkpay.gateway.channel.ChannelProtocol;
import com.linkpay.gateway.channel.ChannelRegistry;
import com.linkpay.type.TxnType;

/**
 * cashup（Cashlez CDCP）渠道（实现 {@link Channel} SPI）。
 *
 * <p>
 * cashup 是 HTTP/JSON 协议渠道，因此 {@link #protocol()} 返回 {@link ChannelProtocol#HTTP_JSON}，
 * 是本项目第一个真正落地的非 8583 渠道。
 * 首期支持刷卡消费、消费撤销、消费冲正三类交易。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public class CashupChannel implements Channel {

	/** cashup 支持的交易类型 */
	private static final Set<TxnType> SUPPORTED_TYPES = new HashSet<TxnType>(Arrays.asList(
			TxnType.SALE,
			TxnType.VOID,
			TxnType.SALE_REVERSAL));

	private final CashupConnector connector = new CashupConnector();
	private final ChannelKeyManager keyManager = new CashupKeyManager(connector);

	/** 交易类型 → 转发执行器构造器 */
	private final Map<TxnType, RedirectProvider> redirectProviders = new EnumMap<TxnType, RedirectProvider>(TxnType.class);

	private interface RedirectProvider {
		ChannelRedirect newInstance();
	}

	public CashupChannel() {
		redirectProviders.put(TxnType.SALE, new RedirectProvider() {
			@Override
			public ChannelRedirect newInstance() {
				return new CashupSale();
			}
		});
		redirectProviders.put(TxnType.VOID, new RedirectProvider() {
			@Override
			public ChannelRedirect newInstance() {
				return new CashupVoid();
			}
		});
		redirectProviders.put(TxnType.SALE_REVERSAL, new RedirectProvider() {
			@Override
			public ChannelRedirect newInstance() {
				return new CashupReversal();
			}
		});
		ChannelRegistry.register(this);
	}

	@Override
	public String appCode() {
		return "CASHUP";
	}

	@Override
	public String name() {
		return "cashup";
	}

	@Override
	public ChannelProtocol protocol() {
		return ChannelProtocol.HTTP_JSON;
	}

	@Override
	public boolean supports(TxnType txnType) {
		return SUPPORTED_TYPES.contains(txnType);
	}

	@Override
	public ChannelConnector connector() {
		return connector;
	}

	@Override
	public ChannelKeyManager keyManager() {
		return keyManager;
	}

	@Override
	public ChannelRedirect redirect(TxnType txnType) {
		RedirectProvider provider = redirectProviders.get(txnType);
		return provider == null ? null : provider.newInstance();
	}
}
