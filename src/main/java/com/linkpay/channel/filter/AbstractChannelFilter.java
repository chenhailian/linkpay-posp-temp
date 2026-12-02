package com.linkpay.channel.filter;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jpos.core.Configuration;
import org.jpos.core.ConfigurationException;
import org.jpos.iso.ISOChannel;
import org.jpos.iso.ISOMsg;
import org.jpos.iso.packager.GenericPackager;
import org.jpos.space.Space;
import org.jpos.space.SpaceFactory;
import org.jpos.util.LogEvent;

/**
 * 抽象的渠道报文解析器<br/>
 * 在对接的上游渠道中，报文解析器需要继承本类
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-10-18 下午9:17:50
 */
public abstract class AbstractChannelFilter extends AbstractFilter {

	/**
	 * 报文的存储容器
	 */
	@SuppressWarnings("rawtypes")
	private Space space = SpaceFactory.getSpace(handler.getAppCode().toLowerCase());

	/**
	 * 渠道返回报文的存储有效时间<br/>
	 * 默认为5分钟
	 */
	private long timeout = 300000;
	/**
	 * 心跳包的日志
	 */
	private Log testLog = LogFactory.getLog("testLog");

	@Override
	protected String incoming() {
		return "转发回应";
	}

	@Override
	protected String outgoing() {
		return "转发请求";
	}

	/**
	 * 初始化配置信息
	 */
	@Override
	public void setConfiguration(Configuration cfg) throws ConfigurationException {
		super.setConfiguration(cfg);

		/** 设置渠道返回报文的保留时间 **/
		timeout = cfg.getLong("timeout", 300000);
	}

	/**
	 * 打印上送给畅捷以及畅捷下发的日志<br/>
	 * 如果是钱宝渠道的签到和消费，则上游可能会把报文头改了，此时以报文体的关键信息为准
	 */
	@Override
	public ISOMsg filter(ISOChannel channel, ISOMsg msg, LogEvent evt) throws VetoException {
		if (isHeartBeat(msg)) {
			return processHeartBeatMessage(msg);
		} else {
			if (msg.getDirection() == ISOMsg.INCOMING) {// 上游渠道返回报文
				storeChannelMessage(msg);
			}
			dump(msg, handler.getName(), typeMemo(msg));
			return msg;
		}
	}

	/**
	 * 处理心跳包
	 *
	 * @param msg
	 * @return
	 */
	private ISOMsg processHeartBeatMessage(ISOMsg msg) {
		if (msg.getDirection() == ISOMsg.INCOMING) {
			testLog.info("接收" + handler.getName() + "的心跳包[" + msg.getString(39) + "]");
		} else {
			testLog.info("发送心跳包给" + handler.getName() + "[" + msg.getString(60) + "]");
		}
		return msg;
	}

	/**
	 * 保存渠道返回的报文信息
	 *
	 * @param msg
	 */
	@SuppressWarnings("unchecked")
	private void storeChannelMessage(ISOMsg msg) {
		String key = handler.getPacketKey(msg);
		space.out(key, msg, timeout);
		logger.info("保存接收到" + handler.getName() + "的报文[" + key + "]");
	}

	@Override
	public GenericPackager getHeadPackager() {
		return handler.getHeadPackager();
	}

	/**
	 * 判断是否属于心跳包
	 *
	 * @param msg
	 * @return
	 */
	protected abstract boolean isHeartBeat(ISOMsg msg);
}
