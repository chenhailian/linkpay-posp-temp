package com.linkpay.channel.abs;

import java.text.SimpleDateFormat;

import com.alibaba.fastjson2.JSONObject;
import com.linkpay.framework.util.StrUtil;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jpos.iso.BaseChannel;
import org.jpos.iso.ISOChannel;
import org.jpos.iso.ISOPackager;
import org.jpos.q2.iso.ChannelAdaptor;
import org.jpos.space.Space;
import org.jpos.space.SpaceFactory;
import org.jpos.util.NameRegistrar;

import com.linkpay.bank.service.BankMerchService;
import com.linkpay.channel.inter.ChannelComm;
import com.linkpay.channel.inter.Handler;

/**
 * 处理各个渠道通讯的基础类
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-9 下午4:08:47
 */
public abstract class AbstractComm implements ChannelComm {

	/**
	 * 通讯的工具类
	 */
	protected ChannelAdaptor adaptor;
	/**
	 * 日志对象
	 */
	protected Log logger = getLogger();
	/**
	 * 渠道处理的接口
	 */
	protected Handler handler = getChannelHandler();
	/**
	 * 通讯的TPDU
	 */
	protected String tpdu = handler.getTpdu();
	/**
	 * 报文头的解析器
	 */
	protected ISOPackager headPackager = handler.getHeadPackager();
	/**
	 * 报文体的解析器
	 */
	protected ISOPackager bodyPackager = handler.getBodyPackager();
	/**
	 * 报文集合
	 */
	@SuppressWarnings("rawtypes")
	protected Space space = SpaceFactory.getSpace(handler.getAppCode().toLowerCase());
	/**
	 * 渠道商户的业务处理层
	 */
	protected BankMerchService merchService = new BankMerchService(logger);
	/**
	 * 主密钥下载和签到的时间格式
	 */
	protected SimpleDateFormat FULL_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

	/**
	 * 构造方法
	 */
	public AbstractComm() {
		try {
			String key = "client_" + handler.getAppCode().toLowerCase();
			adaptor = (ChannelAdaptor) NameRegistrar.get(key);
		} catch (Exception e) {
			logger.error("与渠道通讯的工具类获取失败", e);
		}
	}

	/**
	 * 获取配置的 host 地址
	 * 通过反射从 ChannelAdaptor 的 channel 实例获取
	 *
	 * @return host 地址，获取失败返回 null
	 */
	protected String getHost() {
		try {
			// 通过反射获取 ChannelAdaptor 的 channel 字段
			if (adaptor != null) {
				java.lang.reflect.Field field = adaptor.getClass().getDeclaredField("channel");
				field.setAccessible(true);
				Object channel = field.get(adaptor);

				// 如果 channel 是 AbstractAdaptor 的实例
				if (channel instanceof AbstractAdaptor) {
					AbstractAdaptor abstractAdaptor = (AbstractAdaptor) channel;
					return abstractAdaptor.getConfiguredHost();
				}

				// 如果是 BaseChannel 的实例
				if (channel instanceof BaseChannel) {
					BaseChannel baseChannel = (BaseChannel) channel;
					return baseChannel.getHost();
				}
			}
		} catch (Exception e) {
			logger.error("获取 host 配置失败", e);
		}
		return null;
	}


	/**
	 * 获取完整的 baseUrl + endpoint
	 *
	 * @param hostUrl API 端点路径
	 * @return 完整的 URL
	 */
	protected String buildBaseUrl(String hostUrl) {

		// Smart web provide DEV  环境
		// https://tucanos-miniatm.cashlez.com
		// PRE 环境
		// hostUrl = "https://octopus-decoupling.cashlez.com";

		// cashup provide new params
		// hostUrl = "https://tucanos-miniatm.cashlez.com";
        if (StrUtil.isEmpty(hostUrl)) {
			throw new RuntimeException("无法获取 host url 配置");
		}

		// 如果 host 已经包含协议，直接使用
		String baseUrl;
		if (hostUrl.startsWith("http://") || hostUrl.startsWith("https://")) {
			baseUrl = hostUrl;
		} else {
			// 否则默认添加 https://
			baseUrl = "https://" + hostUrl;
		}

		return baseUrl;
	}

	/**
	 * 获取日志对象
	 *
	 * @return
	 */
	protected Log getLogger() {
		return LogFactory.getLog(AbstractComm.class);
	}

	/**
	 * 获取渠道处理的实现类
	 *
	 * @return
	 */
	protected abstract Handler getChannelHandler();

}
