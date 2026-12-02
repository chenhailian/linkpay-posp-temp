package com.linkpay.channel.abs;

import java.text.SimpleDateFormat;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jpos.iso.ISOPackager;
import org.jpos.q2.iso.ChannelAdaptor;
import org.jpos.space.Space;
import org.jpos.space.SpaceFactory;
import org.jpos.util.NameRegistrar;

import com.linkpay.bank.service.BankMerchService;
import com.linkpay.channel.inter.Handler;

/**
 * 处理各个渠道通讯的基础类
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-9 下午4:08:47
 */
public abstract class AbstractComm {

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
