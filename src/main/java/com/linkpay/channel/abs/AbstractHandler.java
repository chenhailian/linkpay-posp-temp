package com.linkpay.channel.abs;

import java.io.File;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jpos.iso.ISOUtil;
import org.jpos.iso.packager.GenericPackager;

import com.linkpay.channel.inter.Handler;
import com.linkpay.framework.util.I18nUtil;

/**
 * 各个渠道抽象的处理类
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-10-20 下午11:06:14
 */
public abstract class AbstractHandler implements Handler {

	/**
	 * 定义日志对象
	 */
	protected Log logger = LogFactory.getLog(AbstractHandler.class);

	/**
	 * 定义字符编码<br/>
	 * 目前的情况：只有燎原通道的第51域使用UTF-8编码，<br/>
	 * 其它通道，或者其它域均使用GBK编码。<br/>
	 *
	 * @return
	 */
	protected Charset encoding() {
		return StandardCharsets.UTF_8;
	}

	/**
	 * 获取报文头的解析器
	 */
	@Override
	public GenericPackager getHeadPackager() {
		return getPackager("cfg/packager/pos_header.xml");
	}

	/**
	 * 获取报文体的解析器
	 */
	@Override
	public GenericPackager getBodyPackager() {
		return getPackager("cfg/packager/pos_body.xml");
	}

	/**
	 * 获取报文的解析器
	 * @param path
	 * @return
	 */
	protected GenericPackager getPackager(String path){
		try {
			File file = new File(path);
			if (!file.exists()) {
				throw new Exception(I18nUtil.getMessage("packager.not.found", file.getAbsolutePath()));
			}
			return new GenericPackager(path);
		} catch (Exception e) {
			logger.error("初始化报文头解析器失败", e);
			return null;
		}
	}

	/**
	 * 通用信息的解析<br/>
	 * 用于将字符串的十六进制转成GBK编码的原始字符串。<br/>
	 * <br/>
	 * 例如：<br/>
	 * 313233343536转成123456<br/>
	 *
	 * @param value
	 * @return
	 * @throws Exception
	 */
	public String parseCommonValue(String value) throws Exception {
		return parseCommonValue(value, encoding(), null);
	}

	/**
	 * 通用信息的解析<br/>
	 * 用于将字符串的十六进制转成指定编码的原始字符串,并在其后附上中文说明。<br/>
	 *
	 * @param value
	 *            十六进制格式的字符串
	 * @param encoding
	 *            字符串的编码
	 * @param fieldDesc
	 *            字符串的中文说明
	 * @return
	 * @throws Exception
	 */
	public String parseCommonValue(String value, Charset encoding, String fieldDesc) throws Exception {
		String result = new String(ISOUtil.hex2byte(value), encoding);
		if (fieldDesc == null) {
			return "\t[" + result + "]\r\n";
		} else {
			return "\t[" + result + "][" + fieldDesc + "]\r\n";
		}
	}

	/**
	 * 解析56域的信息<br/>
	 * 根据目前对接的通道来看，第56域用于存放交易的失败原因。<br/>
	 * 本方法用于将十六进制的失败原因转成原始的失败原因。
	 *
	 * @param value
	 *            十六进制的失败原因
	 * @return
	 * @throws Exception
	 */
	public String parseField56(String value) throws Exception {
		return parseCommonValue(value, encoding(), "Response Code Description");
	}

}
