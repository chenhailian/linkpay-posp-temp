package com.linkpay.actor;

import java.io.Serializable;
import java.text.SimpleDateFormat;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jpos.core.Configurable;
import org.jpos.core.Configuration;
import org.jpos.core.ConfigurationException;
import org.jpos.transaction.AbortParticipant;
import org.jpos.transaction.TransactionParticipant;

import com.linkpay.channel.pos.PosHandler;

/**
 * 抽象的业务处理器
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-9 上午11:47:00
 */
public abstract class AbstractActor implements Configurable, TransactionParticipant, AbortParticipant {

	/**
	 * 配置信息
	 */
	protected Configuration cfg;
	/**
	 * 日志对象
	 */
	protected Log logger = LogFactory.getLog(AbstractActor.class);
	/**
	 * 交易日期的格式
	 */
	protected SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
	/**
	 * 交易时间的格式
	 */
	protected SimpleDateFormat timeFormat = new SimpleDateFormat("HHmmss");
	/**
	 * 交易日期的格式
	 */
	protected SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
	/**
	 * 交易时间的格式
	 */
	protected SimpleDateFormat TIME_FORMAT = new SimpleDateFormat("HH:mm:ss");
	/**
	 * 交易日期时间的格式
	 */
	protected SimpleDateFormat FULL_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
	/**
	 * POS报文的处理类
	 */
	protected PosHandler posHandler = new PosHandler();

	/**
	 * 主体方法
	 */
	@Override
	public int prepare(long id, Serializable context) {
		return PREPARED | NO_JOIN;
	}

	/**
	 * 方法调用成功，执行此方法
	 */
	@Override
	public void commit(long id, Serializable context) {
	}

	/**
	 * 方法调用失败之后，执行该方法
	 */
	@Override
	public void abort(long id, Serializable context) {
	}

	/**
	 * 获取配置信息
	 */
	@Override
	public void setConfiguration(Configuration cfg) throws ConfigurationException {
		this.cfg = cfg;
	}

	/**
	 * 不管前面的验证是否成功，后续的该方法均会调用
	 */
	@Override
	public int prepareForAbort(long id, Serializable context) {
		return PREPARED | NO_JOIN;
	}

}
