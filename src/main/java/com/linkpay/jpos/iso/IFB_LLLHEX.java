package com.linkpay.jpos.iso;

import org.jpos.iso.HexNibblesPrefixer;
import org.jpos.iso.ISOBinaryFieldPackager;
import org.jpos.iso.LiteralBinaryInterpreter;

/**
 * 用于解析通道方的48域
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-6-20 下午7:50:25
 */
public class IFB_LLLHEX extends ISOBinaryFieldPackager {
	public IFB_LLLHEX() {
		super(LiteralBinaryInterpreter.INSTANCE, HexNibblesPrefixer.LLL);
	}

	public IFB_LLLHEX(int len, String description) {
		super(len, description, LiteralBinaryInterpreter.INSTANCE, HexNibblesPrefixer.LLL);
		checkLength(len, 999);
	}

	public void setLength(int len) {
		checkLength(len, 999);
		super.setLength(len);
	}
}
