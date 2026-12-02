package com.linkpay.channel.abs;

import java.io.IOException;
import java.net.ServerSocket;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jpos.iso.ISOException;
import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOPackager;
import org.jpos.iso.channel.NACChannel;
import org.jpos.iso.packager.GenericPackager;

import com.linkpay.channel.inter.Handler;

/**
 * 与渠道通讯的基础类<br/>
 * 用于新增心跳包
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-10-21 下午2:58:10
 */
public abstract class AbstractAdaptor extends NACChannel {

	/**
	 * 自定义心跳包
	 */
	private ISOMsg request;
	/**
	 * 获取渠道报文的处理类
	 */
	protected Handler handler = getHandler();
	/**
	 * 日志对象
	 */
	protected Log logger = getChannelLogger();

	/**
	 * 构造方法
	 */
	public AbstractAdaptor() {
		super();
		initialMessage();
	}

	/**
	 * 构造方法
	 */
	public AbstractAdaptor(ISOPackager p, byte[] TPDU, ServerSocket serverSocket) throws IOException {
		super(p, TPDU, serverSocket);
		initialMessage();
	}

	/**
	 * 构造方法
	 */
	public AbstractAdaptor(ISOPackager p, byte[] TPDU) throws IOException {
		super(p, TPDU);
		initialMessage();
	}

	/**
	 * 构造方法
	 */
	public AbstractAdaptor(String host, int port, ISOPackager p, byte[] TPDU) {
		super(host, port, p, TPDU);
		initialMessage();
	}

	/**
	 * 获取日志对象
	 *
	 * @return
	 */
	protected Log getChannelLogger() {
		return LogFactory.getLog("testLog");
	}

	/**
	 * 初始化心跳包
	 */
	private void initialMessage(){
		try {
			request = buildMessage();
			request.setHeader(getMessageHeader());
			request.setPackager(getMessagePackage());
		} catch (Exception e) {
			logger.error("初始化心跳包失败", e);
		}
	}

	/**
	 * 发送心跳包
	 */
	@Override
	public void sendKeepAlive() throws IOException {
		try {
			send(request);
		} catch (ISOException e) {
			logger.error("心跳包发送失败", e);
		}
	}

	/**
	 * 获取渠道报文的处理类
	 * @return
	 */
	public abstract Handler getHandler();

	/**
	 * 构造心跳报文
	 *
	 * @return
	 * @throws Exception
	 */
	protected abstract ISOMsg buildMessage() throws Exception;

	/**
	 * 构造报文头信息
	 *
	 * @return
	 * @throws Exception
	 */
	protected abstract byte[] getMessageHeader() throws Exception;

	/**
	 * 获取报文体的解析器
	 *
	 * @return
	 * @throws Exception
	 */
	protected abstract GenericPackager getMessagePackage() throws Exception;

	/**
	 * 获取配置的 host 地址
	 * 可以在子类中通过此方法访问 JPOS 注入的 host 配置
	 *
	 * @return host 地址
	 */
	public String getConfiguredHost() {
		return this.getHost();
	}

	/**
	 * 获取配置的 port 端口
	 *
	 * @return port 端口
	 */
	public int getConfiguredPort() {
		return this.getPort();
	}

}
