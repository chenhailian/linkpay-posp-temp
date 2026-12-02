package com.linkpay.gateway.channel;

import java.util.HashMap;
import java.util.Map;

import com.linkpay.type.TxnType;

/**
 * 渠道 SPI 注册中心。
 *
 * <p>
 * 面向 {@link Channel} 接口的注册与查询，作为阶段二引入的 SPI 落地基础。
 * 新增渠道实现 {@link Channel} 后调用 {@link #register(Channel)} 即可接入，
 * 无需改动路由分发逻辑。
 * </p>
 *
 * <p>
 * 当前阶段仅搭好抽象与注册能力，存量的 {@code ChannelFactory} 分发逻辑暂不迁移，
 * 待每个渠道真正完成三组件拆分后再整体切换到本 SPI（增量演进）。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public final class ChannelRegistry {

	/** AppCode → 渠道实现 */
	private static final Map<String, Channel> CHANNELS = new HashMap<String, Channel>();

	private ChannelRegistry() {
	}

	/**
	 * 注册一个渠道。
	 *
	 * @param channel 渠道实现
	 */
	public static void register(Channel channel) {
		if (channel == null) {
			throw new IllegalArgumentException("channel 不能为空");
		}
		CHANNELS.put(channel.appCode(), channel);
	}

	/**
	 * 按 AppCode 查询渠道。
	 *
	 * @param appCode 渠道 AppCode
	 * @return 渠道实现，未注册返回 null
	 */
	public static Channel get(String appCode) {
		return CHANNELS.get(appCode);
	}

	/**
	 * 查找支持指定交易类型的首个渠道。
	 *
	 * @param txnType 交易类型
	 * @return 匹配的渠道，无匹配返回 null
	 */
	public static Channel findByTxnType(TxnType txnType) {
		for (Channel channel : CHANNELS.values()) {
			if (channel.supports(txnType)) {
				return channel;
			}
		}
		return null;
	}
}
