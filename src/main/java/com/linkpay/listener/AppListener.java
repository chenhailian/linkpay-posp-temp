package com.linkpay.listener;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.http.util.TextUtils;
import org.jpos.core.Configurable;
import org.jpos.core.Configuration;
import org.jpos.core.ConfigurationException;
import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISORequestListener;
import org.jpos.iso.ISOSource;
import org.jpos.space.Space;
import org.jpos.space.SpaceFactory;
import org.jpos.transaction.Context;

import com.linkpay.channel.pos.PosHandler;
import com.linkpay.framework.util.StrUtil;
import com.linkpay.util.ContextUtil;

/**
 * POS监听器,业务处理的入口点
 *
 * @author CHAN
 * @date 2015-2-28
 */
public class AppListener implements ISORequestListener, Configurable {

	/**
	 * 事务处理的队列集合<br/>
	 * 在02_server_pos.xml文件中的request-listener属性中进行配置<br/>
	 * 必须与03_txnmgr.xml文件中的space属性一致<br/>
	 */
	@SuppressWarnings("rawtypes")
	private Space space;
	/**
	 * 事务处理的队列名称<br/>
	 * 在02_server_pos.xml文件中的request-listener属性中进行配置<br/>
	 * 必须与03_txnmgr.xml文件中的queue属性一致<br/>
	 */
	private String queue;
	/**
	 * 事务处理的超时时间<br/>
	 * 在02_server_pos.xml文件中的request-listener属性中进行配置
	 */
	private long timeout;
	/**
	 * POS报文的解析工具类
	 */
	private PosHandler posHandler = new PosHandler();

	/**
	 * 日志记录对象
	 */
	private Log logger = LogFactory.getLog(AppListener.class);

	@Override
	public void setConfiguration(Configuration cfg) throws ConfigurationException {
		queue = cfg.get("queue");
		if (StrUtil.isEmpty(queue)) {
			logger.error("队列名称不能为空");
		}
		timeout = cfg.getLong("timeout", 30000);
		String spaceName = cfg.get("space");
		if (StrUtil.isEmpty(spaceName)) {
			logger.error("队列集合对象名称不能为空");
		}
		space = SpaceFactory.getSpace(spaceName);
	}

	/**
	 * 进行业务处理
	 */
	@SuppressWarnings("unchecked")
	public boolean process(ISOSource source, ISOMsg request) {
		Context context = new Context();

		/** 保存POS机与平台通讯的NACChannel对象 **/
		ContextUtil.putSource(context, source);

		/** 保存POS机请求的报文信息 **/
		ContextUtil.putPosRequestMsg(context, request);

		/** 保存请求的时间信息 **/
		ContextUtil.putRequestDate(context, new Date());

		try {
			/**  保存POS上送的交易类型  **/
			ContextUtil.putPosMsgType(context, request);

			/** 保存POS上送的第46域的信息 **/
			if (request.hasField(46)) {
				Map<String, String> posField46 = posHandler.mapFromF46(request.getString(46));
				ContextUtil.putPosField46(context, posField46);
			}else{
				ContextUtil.putPosField46(context, new HashMap<String, String>());
			}

			/** 保存POS上送的第51域的信息 **/
			if (request.hasField(51)) {
				Map<String, String> posField51 = posHandler.mapFromF51(request.getString(51));
				ContextUtil.putPosField51(context, posField51);
				ContextUtil.putAppVersion(posField51.get("DF11"));
				if(TextUtils.isEmpty(posField51.get("DF10"))){
					ContextUtil.putModuleName("P62");
					logger.info("Default ModuleName: P62");
				}else{
					ContextUtil.putModuleName(posField51.get("DF10"));
					logger.info("ModuleName: " + ContextUtil.getModuleName());
				}
				logger.info("AppVersion: " + ContextUtil.getAppVersion());
			}else{
				ContextUtil.putPosField51(context, new HashMap<String, String>());
			}
		} catch (Exception e) {
			logger.error("报文第46/51域解析失败", e);
		}
		space.out(queue, context, timeout);
		return true;
	}

}
