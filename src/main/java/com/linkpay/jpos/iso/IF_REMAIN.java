package com.linkpay.jpos.iso;

import org.jpos.iso.*;

/**
 * 用于解析POS的主体报文
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-6-20 下午7:50:41
 */
public class IF_REMAIN extends ISOBinaryFieldPackager {

	protected LiteralBinaryInterpreter interpreter;
	protected Prefixer prefixer;

	public IF_REMAIN() {
		this.interpreter = LiteralBinaryInterpreter.INSTANCE;
		this.prefixer = NullPrefixer.INSTANCE;
	}

	@Override
	public byte[] pack(ISOComponent c) throws ISOException {
		byte[] data = c.getBytes();
		return data;
	}

	@Override
	public int unpack(ISOComponent c, byte[] b, int offset) throws ISOException {
		byte[] data = new byte[b.length - offset];
		System.arraycopy(b, offset, data, 0, data.length);
		c.setValue(data);
		return b.length;
	}
}
