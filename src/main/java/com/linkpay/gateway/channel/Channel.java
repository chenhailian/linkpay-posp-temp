package com.linkpay.gateway.channel;

import com.linkpay.channel.inter.ChannelRedirect;
import com.linkpay.type.TxnType;

/**
 * 渠道能力 SPI。
 *
 * <p>
 * 定义渠道的对外能力契约，取代硬编码的分发逻辑。一个渠道实现本接口后即可注册进
 * 路由注册表，新增渠道无需改动分发代码（开闭原则）。
 * </p>
 *
 * <p>渠道需声明三件事：</p>
 * <ul>
 * <li>{@link #appCode()}：渠道唯一标识；</li>
 * <li>{@link #protocol()}：所采用的通讯协议；</li>
 * <li>{@link #supports(TxnType)}：支持哪些交易类型。</li>
 * </ul>
 *
 * <p>
 * 协议相关组件（连接器、密钥管理）通过对应的 getter 暴露，作为渠道的能力组件统一承载；
 * 单笔交易的转发执行器通过 {@link #redirect(TxnType)} 产出。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public interface Channel {

	/**
	 * 渠道唯一标识（AppCode）。
	 *
	 * @return AppCode
	 */
	String appCode();

	/**
	 * 渠道名称。
	 *
	 * @return 名称
	 */
	String name();

	/**
	 * 渠道所采用的通讯协议。
	 *
	 * @return 协议类型
	 */
	ChannelProtocol protocol();

	/**
	 * 判断渠道是否支持该交易类型。
	 *
	 * @param txnType 交易类型
	 * @return 支持返回 true
	 */
	boolean supports(TxnType txnType);

	/**
	 * 获取该渠道的通讯连接器。
	 *
	 * @return 连接器
	 */
	ChannelConnector connector();

	/**
	 * 获取该渠道的密钥管理器。
	 *
	 * @return 密钥管理器
	 */
	ChannelKeyManager keyManager();

	/**
	 * 产出该渠道某交易类型的转发执行器。
	 *
	 * @param txnType 交易类型
	 * @return 转发执行器，不支持该交易类型返回 null
	 */
	ChannelRedirect redirect(TxnType txnType);
}
