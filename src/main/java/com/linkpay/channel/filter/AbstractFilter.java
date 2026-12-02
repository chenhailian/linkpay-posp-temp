package com.linkpay.channel.filter;

import java.util.Arrays;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jpos.core.Configurable;
import org.jpos.core.Configuration;
import org.jpos.core.ConfigurationException;
import org.jpos.iso.ISOFilter;
import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOPackager;
import org.jpos.iso.ISOUtil;
import org.jpos.iso.packager.GenericPackager;

import com.linkpay.channel.inter.Handler;
import com.linkpay.framework.util.StrUtil;

/**
 * 抽象的报文解析器<br/>
 * 去掉channel-adaptor.channel的logger属性(Q2)，则不会打印xml格式的心跳包日志
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-10-17 下午10:36:02
 */
public abstract class AbstractFilter implements ISOFilter, Configurable {

	/**
	 * 是否打印16进制<br/>
	 * 默认值：需要打印(true)
	 */
	protected boolean hexDump = false;
	/**
	 * 需要脱敏的域
	 */
	private int[] encryptFields;
	/**
	 * 日志对象
	 */
	protected Log logger = getLogger();
	/**
	 * 获取报文的处理器
	 */
	protected Handler handler = getHandler();
	/**
	 * 报文头的解析器<br/>
	 * 默认的解析文件位置:cfg/packager/pos_header.xml
	 */
	protected ISOPackager headPackager = getHeadPackager();

	/**
	 * 初始化配置信息
	 */
	@Override
	public void setConfiguration(Configuration cfg) throws ConfigurationException {

		/** 设置是否需要打印十六进制的报文信息 **/
		hexDump = cfg.getBoolean("hex-dump", false);

		/** 设置需要脱敏的某些域 **/
		encryptFields = cfg.getInts("encrypt");
	}

	/**
	 * 获取日志对象
	 *
	 * @return
	 */
	protected Log getLogger() {
		return LogFactory.getLog(AbstractFilter.class);
	}

	/**
	 * 获取报文头解析器
	 *
	 * @return
	 */
	public abstract GenericPackager getHeadPackager();

	/**
	 * 打印报文
	 *
	 * @param msg
	 * @param codeMemo
	 * @throws Exception
	 */
	protected void dump(ISOMsg msg, String channelName, String codeMemo) {
		try {
			StringBuffer sb = new StringBuffer();
			sb.append("============ ");
			if (!StrUtil.isEmpty(channelName)) {
				sb.append("[" + channelName + "]");
			}
			sb.append("[" + codeMemo + "]");
			if (msg.getDirection() == ISOMsg.INCOMING) {
				sb.append("[" + incoming() + "]");
			} else {
				sb.append("[" + outgoing() + "]");
			}
			sb.append(" ============\r\n");
			sb.append(dumpHeader(msg, 2));
			sb.append(dumpBody(msg, 64));
			logger.info(sb.toString());
		} catch (Exception e) {
			logger.error("日志打印失败", e);
		}
	}

	/**
	 * 打印报文头
	 *
	 * @return
	 * @throws Exception
	 */
	private String dumpHeader(ISOMsg msg, int maxValidField) throws Exception {
		StringBuffer message = new StringBuffer();
		byte[] header = msg.getHeader();
		try {
			ISOMsg m = new ISOMsg();
			m.setPackager(headPackager);
			m.unpack(header);
			for (int i = 0; i <= maxValidField; i++) {
				if (!m.hasField(i)) {
					continue;
				}
				String value = m.getString(i);
				int length = value.getBytes().length;
				message.append("[");
				message.append(ISOUtil.padleft(Integer.toString(i), 3, '0'));
				message.append("] [");
				message.append(ISOUtil.padleft(Integer.toString(length), 3, '0'));
				message.append("] [");
				message.append(value);
				message.append("][");
				message.append(headPackager.getFieldDescription(m, i));
				message.append("]\r\n");
			}
			if (hexDump) {
				message.append("十六进制\r\n");
				message.append(ISOUtil.hexdump(header));
			}
			return message.toString();
		} catch (Exception e) {
			throw e;
		}
	}

	/**
	 * 打印报文体
	 *
	 * @return
	 * @throws Exception
	 */
	private String dumpBody(ISOMsg msg, int maxValidField) throws Exception {
		StringBuffer message = new StringBuffer();
		try {
			ISOPackager packager = msg.getPackager();
			String field0 = msg.getString(0);
			String field60 = msg.getString(60);
			for (int i = 0; i <= maxValidField; i++) {
				if (!msg.hasField(i)) {
					continue;
				}
				String fieldValue = msg.getString(i);
				String value = fieldValue;
				int length = value.getBytes().length;
				if (this.encryptFields != null) {
					Arrays.sort(this.encryptFields);
					if (Arrays.binarySearch(this.encryptFields, i) > -1) {
						value = ISOUtil.protect(value);
					}
				}
				message.append("[");
				message.append(ISOUtil.padleft(Integer.toString(i), 3, '0'));
				message.append("] [");
				message.append(ISOUtil.padleft(Integer.toString(length), 4, '0'));
				message.append("] [");
				message.append(value);
				message.append("][");
				message.append(packager.getFieldDescription(msg, i));
				message.append("]\r\n");
				if (i != 0 && i != 60) {
					message.append(parseSubField(i, field0, field60, fieldValue));
				}
			}
			if (hexDump) {
				byte[] body = msg.pack();
				message.append("十六进制\r\n");
				message.append(ISOUtil.hexdump(body));
			}
			return message.toString();
		} catch (Exception e) {
			throw e;
		}
	}

	/**
	 * 获取渠道报文的处理类
	 *
	 * @return
	 */
	public abstract Handler getHandler();

	/**
	 * 获取报文方向的说明
	 *
	 * @return
	 */
	protected abstract String incoming();

	/**
	 * 获取报文方向的说明
	 *
	 * @return
	 */
	protected abstract String outgoing();

	/**
	 * 获取报文类型
	 *
	 * @param msg
	 * @return
	 */
	protected abstract String typeMemo(ISOMsg msg);

	/**
	 * 解析各个子域的信息
	 *
	 * @param index
	 * @param field0
	 * @param field60
	 * @param value
	 * @return
	 */
	protected abstract String parseSubField(int index, String field0, String field60, String value);
}
