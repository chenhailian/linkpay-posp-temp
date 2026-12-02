package com.linkpay.gateway.channel.impl.kaidianbao;

import com.linkpay.channel.kaidianbao.KaiDianBaoHandler;
import com.linkpay.channel.kaidianbao.impl.KaiDianBaoEleSign;
import com.linkpay.channel.kaidianbao.impl.KaiDianBaoQrcodePay;
import com.linkpay.channel.kaidianbao.impl.KaiDianBaoQrcodeQuery;
import com.linkpay.channel.kaidianbao.impl.KaiDianBaoSale;
import com.linkpay.channel.inter.ChannelRedirect;
import com.linkpay.gateway.channel.Channel;
import com.linkpay.gateway.channel.ChannelConnector;
import com.linkpay.gateway.channel.ChannelKeyManager;
import com.linkpay.gateway.channel.ChannelProtocol;
import com.linkpay.gateway.channel.ChannelRegistry;
import com.linkpay.type.TxnType;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 开店宝渠道（实现 {@link Channel} SPI）。
 *
 * <p>
 * 汇总开店宝的协议类型、支持交易类型及三组件（连接器/密钥/字段映射），
 * 并自动注册进 {@link ChannelRegistry}。作为渠道 SPI 的第一个完整实现样例。
 * </p>
 *
 * <p>
 * 交易类型 → 转发执行器的映射内聚在本实现中，路由分发只需按 {@code appCode}
 * 从注册表取出 {@link Channel} 再调用 {@link #redirect(TxnType)}，无需感知具体实现类。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public class KaiDianBaoChannel implements Channel {

	/** 开店宝支持的交易类型 */
	private static final Set<TxnType> SUPPORTED_TYPES = new HashSet<TxnType>(Arrays.asList(
			TxnType.SALE,
			TxnType.QRCODE_PAY,
			TxnType.QRCODE_QUERY,
			TxnType.ELE_SIGN));

	private final KaiDianBaoConnector connector = new KaiDianBaoConnector();
	private final ChannelKeyManager keyManager = new KaiDianBaoKeyManager(connector);
	/** 渠道元信息来源（appCode/name 唯一硬编码点） */
	private final KaiDianBaoHandler handler = new KaiDianBaoHandler();

	/** 交易类型 → 转发执行器构造器 */
	private final Map<TxnType, RedirectProvider> redirectProviders = new EnumMap<TxnType, RedirectProvider>(TxnType.class);

	private interface RedirectProvider {
		ChannelRedirect newInstance();
	}

	public KaiDianBaoChannel() {
		redirectProviders.put(TxnType.SALE, new RedirectProvider() {
			@Override
			public ChannelRedirect newInstance() {
				return new KaiDianBaoSale();
			}
		});
		redirectProviders.put(TxnType.QRCODE_PAY, new RedirectProvider() {
			@Override
			public ChannelRedirect newInstance() {
				return new KaiDianBaoQrcodePay();
			}
		});
		redirectProviders.put(TxnType.QRCODE_QUERY, new RedirectProvider() {
			@Override
			public ChannelRedirect newInstance() {
				return new KaiDianBaoQrcodeQuery();
			}
		});
		redirectProviders.put(TxnType.ELE_SIGN, new RedirectProvider() {
			@Override
			public ChannelRedirect newInstance() {
				return new KaiDianBaoEleSign();
			}
		});
		ChannelRegistry.register(this);
	}

	@Override
	public String appCode() {
		return handler.getAppCode();
	}

	@Override
	public String name() {
		return handler.getName();
	}

	@Override
	public ChannelProtocol protocol() {
		return ChannelProtocol.ISO8583;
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
