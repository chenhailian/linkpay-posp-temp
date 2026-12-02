package com.linkpay.gateway.channel.impl.kaidianbao;

import com.linkpay.gateway.channel.Channel;
import com.linkpay.gateway.channel.ChannelConnector;
import com.linkpay.gateway.channel.ChannelKeyManager;
import com.linkpay.gateway.channel.ChannelProtocol;
import com.linkpay.gateway.channel.ChannelRegistry;
import com.linkpay.type.TxnType;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 开店宝渠道（实现 {@link Channel} SPI）。
 *
 * <p>
 * 汇总开店宝的协议类型、支持交易类型及三组件（连接器/密钥/字段映射），
 * 并自动注册进 {@link ChannelRegistry}。作为渠道 SPI 的第一个完整实现样例。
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
	private final KaiDianBaoFieldMapper fieldMapper = new KaiDianBaoFieldMapper();

	public KaiDianBaoChannel() {
		ChannelRegistry.register(this);
	}

	@Override
	public String appCode() {
		return "KDB";
	}

	@Override
	public String name() {
		return "开店宝";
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

	/**
	 * 获取字段映射器（SPI 未列入 Channel 基接口，作为开店宝附加能力暴露）。
	 *
	 * @return 字段映射器
	 */
	public KaiDianBaoFieldMapper fieldMapper() {
		return fieldMapper;
	}
}
