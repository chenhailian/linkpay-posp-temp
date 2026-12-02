package com.linkpay.util;

import org.jpos.iso.ISOUtil;

import com.linkpay.framework.crypto.Des;

/**
 * MAC计算的工具类
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-9 上午10:38:20
 */
public class MacUtil {

	/**
	 * 银联ECB算法<br/>
	 * 计算MAC的时候，64域必须有值（2进制0），这样pack出来的位图，第64域的位置符号才正确。
	 *
	 * @param key
	 * @param src
	 * @return
	 * @throws Exception
	 */
	public static byte[] ecb(byte[] key, byte[] src) throws Exception {
		int length = src.length;
		int x = length % 8;
		int addLen = 0;
		if (x != 0) {
			addLen = 8 - length % 8;
		}
		int pos = 0;
		byte[] data = new byte[length + addLen];
		System.arraycopy(src, 0, data, 0, length);
		byte[] oper1 = new byte[8];
		System.arraycopy(data, pos, oper1, 0, 8);
		pos += 8;
		for (int i = 1; i < data.length / 8; i++) {
			byte[] oper2 = new byte[8];
			System.arraycopy(data, pos, oper2, 0, 8);
			byte[] t = ISOUtil.xor(oper1, oper2);
			oper1 = t;
			pos += 8;
		}
		byte[] resultBlock = ISOUtil.byte2hex(oper1).toUpperCase().getBytes();
		byte[] front8 = new byte[8];
		System.arraycopy(resultBlock, 0, front8, 0, 8);
		byte[] behind8 = new byte[8];
		System.arraycopy(resultBlock, 8, behind8, 0, 8);
		byte[] desfront8 = Des.encrypt(key, front8);
		byte[] resultXOR = ISOUtil.xor(desfront8, behind8);
		byte[] buff = Des.encrypt(key, resultXOR);
		byte[] retBuf = new byte[8];
		System.arraycopy(ISOUtil.byte2hex(buff).toUpperCase().getBytes(), 0, retBuf, 0, 8);
		return retBuf;
	}
}
