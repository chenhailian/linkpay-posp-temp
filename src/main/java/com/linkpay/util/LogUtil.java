package com.linkpay.util;

import java.util.Arrays;

import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOPackager;
import org.jpos.iso.ISOUtil;

/**
 * 交易报文的日志记录工具类
 *
 * @author CHAN
 * @date 2015-2-28
 */
public class LogUtil {

	/**
	 * 报文
	 */
	private ISOMsg msg;
	/**
	 * 报文头的解析器
	 */
	private ISOPackager headerPackager;
	/**
	 * 需要加密的域
	 */
	private int[] encryptFields = {};

	/**
	 * 构造方法
	 *
	 * @param msg
	 *            报文
	 * @param headerPackager
	 *            报文头的解析器
	 */
	public LogUtil(ISOMsg msg, ISOPackager headerPackager) {
		this.msg = msg;
		this.headerPackager = headerPackager;
	}

	/**
	 * 设置需要加密的字段域
	 *
	 * @param encryptFields
	 */
	public void setEncryptFields(int[] encryptFields) {
		this.encryptFields = encryptFields;
	}

	/**
	 * 打印报文头
	 *
	 * @return
	 * @throws Exception
	 */
	public String dumpHeader(int maxValidField) throws Exception {
		StringBuffer message = new StringBuffer();
		if (this.msg == null || this.headerPackager == null) {
			return message.toString();
		}
		byte[] header = msg.getHeader();
		if (header == null || header.length == 0) {
			return message.toString();
		}
		try {
			ISOMsg m = new ISOMsg();
			m.setPackager(this.headerPackager);
			m.unpack(header);
			message.append("报文头\r\n");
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
				message.append(this.headerPackager.getFieldDescription(m, i));
				message.append("]\r\n");
			}
			message.append("十六进制\r\n");
			message.append(ISOUtil.hexdump(header));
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
	public String dumpBody(int maxValidField, boolean debug) throws Exception {
		StringBuffer message = new StringBuffer();
		if (this.msg == null) {
			return message.toString();
		}
		try {
			ISOPackager packager = msg.getPackager();
			message.append("报文体\r\n");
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
			}
			if (debug) {
				byte[] body = msg.pack();
				message.append("十六进制\r\n");
				message.append(ISOUtil.hexdump(body));
			}
			return message.toString();
		} catch (Exception e) {
			throw e;
		}
	}
}
