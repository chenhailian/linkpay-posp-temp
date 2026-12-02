package com.linkpay.gateway.channel.impl.liaoyuan;

import com.linkpay.channel.inter.ChannelRedirect;
import com.linkpay.channel.liaoyuan.LiaoYuanHandler;
import com.linkpay.channel.liaoyuan.impl.LiaoYuanConsum;
import com.linkpay.channel.liaoyuan.impl.LiaoYuanEleSign;
import com.linkpay.channel.liaoyuan.impl.LiaoYuanEleTicket;
import com.linkpay.channel.liaoyuan.impl.LiaoYuanQrcodePay;
import com.linkpay.channel.liaoyuan.impl.LiaoYuanQrcodeQuery;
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
 * 燎原渠道（实现 {@link Channel} SPI）。
 *
 * <p>
 * 汇总燎原的协议类型、支持交易类型及组件（连接器/密钥/字段映射），
 * 并自动注册进 {@link ChannelRegistry}。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public class LiaoYuanChannel implements Channel {

	/** 燎原支持的交易类型 */
	private static final Set<TxnType> SUPPORTED_TYPES = new HashSet<TxnType>(Arrays.asList(
			TxnType.SALE,
			TxnType.QRCODE_PAY,
			TxnType.QRCODE_QUERY,
			TxnType.ELE_SIGN,
			TxnType.ELE_TICKET));

	private final LiaoYuanConnector connector = new LiaoYuanConnector();
	private final ChannelKeyManager keyManager = new LiaoYuanKeyManager(connector);
	/** 渠道元信息来源（appCode/name 唯一硬编码点） */
	private final LiaoYuanHandler handler = new LiaoYuanHandler();

	/** 交易类型 → 转发执行器构造器 */
	private final Map<TxnType, RedirectProvider> redirectProviders = new EnumMap<TxnType, RedirectProvider>(TxnType.class);

	private interface RedirectProvider {
		ChannelRedirect newInstance();
	}

	public LiaoYuanChannel() {
		redirectProviders.put(TxnType.SALE, new RedirectProvider() {
			@Override
			public ChannelRedirect newInstance() {
				return new LiaoYuanConsum();
			}
		});
		redirectProviders.put(TxnType.QRCODE_PAY, new RedirectProvider() {
			@Override
			public ChannelRedirect newInstance() {
				return new LiaoYuanQrcodePay();
			}
		});
		redirectProviders.put(TxnType.QRCODE_QUERY, new RedirectProvider() {
			@Override
			public ChannelRedirect newInstance() {
				return new LiaoYuanQrcodeQuery();
			}
		});
		redirectProviders.put(TxnType.ELE_SIGN, new RedirectProvider() {
			@Override
			public ChannelRedirect newInstance() {
				return new LiaoYuanEleSign();
			}
		});
		redirectProviders.put(TxnType.ELE_TICKET, new RedirectProvider() {
			@Override
			public ChannelRedirect newInstance() {
				return new LiaoYuanEleTicket();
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
