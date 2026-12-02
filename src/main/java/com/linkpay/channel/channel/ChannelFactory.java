package com.linkpay.channel.channel;

import java.util.HashMap;
import java.util.Map;

import com.linkpay.bank.bean.BankChannelBean;
import com.linkpay.channel.channel.kaidianbao.impl.KaiDianBaoSale;
import com.linkpay.channel.channel.kaidianbao.impl.KaiDianBaoEleSign;
import com.linkpay.channel.channel.kaidianbao.impl.KaiDianBaoQrcodePay;
import com.linkpay.channel.channel.kaidianbao.impl.KaiDianBaoQrcodeQuery;
import com.linkpay.channel.inter.ChannelRedirect;
import com.linkpay.type.Type;
import com.linkpay.type.TxnType;

/**
 * 渠道路由工厂（注册表雏形）
 *
 * <p>
 * 将原本硬编码的 if/else 分支替换为「渠道AppCode → 渠道交易映射表」的注册表结构：
 * 新增渠道只需 {@link #registerChannel} 注册一张交易映射表，无需改动分发逻辑，
 * 为后续接入 HTTP/JSON 等多协议渠道奠定开闭原则基础。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-4 下午12:24:42
 */
public class ChannelFactory {

	/**
	 * 渠道交易实现类的工厂式构造器
	 */
	public interface ChannelRedirectProvider {
		ChannelRedirect newInstance();
	}

	/**
	 * 渠道路由注册表：AppCode → （交易类型 → 实现类构造器）
	 */
	private static final Map<String, Map<TxnType, ChannelRedirectProvider>> CHANNEL_REGISTRY = new HashMap<String, Map<TxnType, ChannelRedirectProvider>>();

	static {
		// 开店宝：使用 8583 协议
		registerChannel("KDB", buildKaiDianBaoRegistry());
	}

	/**
	 * 注册一个渠道及其交易映射表。
	 *
	 * @param appCode 渠道 AppCode（与 BankChannelBean.appCode 对应）
	 * @param registry 交易类型 → 实现类构造器的映射
	 */
	public static void registerChannel(String appCode, Map<TxnType, ChannelRedirectProvider> registry) {
		CHANNEL_REGISTRY.put(appCode, registry);
	}

	/**
	 * 查询所走的渠道
	 *
	 * @param channel 渠道信息
	 * @param type 交易类型
	 * @return 渠道转发实现，未匹配返回 null
	 */
	public static ChannelRedirect query(BankChannelBean channel, Type type) {
		if (channel == null) {
			return null;
		}
		Map<TxnType, ChannelRedirectProvider> channelRegistry = CHANNEL_REGISTRY.get(channel.getAppCode());
		if (channelRegistry == null) {
			return null;
		}

		ChannelRedirectProvider provider = channelRegistry.get(type.getTxnType());
		if (provider == null) {
			return null;
		}
		return provider.newInstance();
	}

	/**
	 * 构建开店宝渠道的交易映射表。
	 *
	 * @return 交易类型 → 实现类构造器
	 */
	private static Map<TxnType, ChannelRedirectProvider> buildKaiDianBaoRegistry() {
		Map<TxnType, ChannelRedirectProvider> registry = new HashMap<TxnType, ChannelRedirectProvider>();

		// 消费
		registry.put(TxnType.SALE, new ChannelRedirectProvider() {
			@Override
			public ChannelRedirect newInstance() {
				return new KaiDianBaoSale();
			}
		});
		// 聚合支付消费
		registry.put(TxnType.QRCODE_PAY, new ChannelRedirectProvider() {
			@Override
			public ChannelRedirect newInstance() {
				return new KaiDianBaoQrcodePay();
			}
		});
		// 聚合支付查询
		registry.put(TxnType.QRCODE_QUERY, new ChannelRedirectProvider() {
			@Override
			public ChannelRedirect newInstance() {
				return new KaiDianBaoQrcodeQuery();
			}
		});
		// 电子签名上送
		registry.put(TxnType.ELE_SIGN, new ChannelRedirectProvider() {
			@Override
			public ChannelRedirect newInstance() {
				return new KaiDianBaoEleSign();
			}
		});

		return registry;
	}

}
