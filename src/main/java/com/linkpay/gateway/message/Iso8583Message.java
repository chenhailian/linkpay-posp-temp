package com.linkpay.gateway.message;

import org.jpos.iso.ISOMsg;

/**
 * ISO8583 报文的协议中立适配器。
 *
 * <p>
 * 包装 {@link ISOMsg}，实现 {@link Message} 接口，作为协议适配层的第一版实现。
 * 使领域编排层可脱离 {@code org.jpos.iso.ISOMsg} 直接操作 8583 报文，
 * 后续可将报文处理逻辑逐步从 {@code ISOMsg} 迁移到 {@link Message}，最终替换内部实现。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public class Iso8583Message implements Message {

	/** 被包装的 jpos 报文 */
	private final ISOMsg delegate;

	public Iso8583Message(ISOMsg delegate) {
		if (delegate == null) {
			throw new IllegalArgumentException("ISOMsg 不能为空");
		}
		this.delegate = delegate;
	}

	/**
	 * 暴露底层 jpos 报文，仅供尚未迁移的存量代码过渡使用。
	 *
	 * @return 底层 ISOMsg
	 */
	public ISOMsg unwrap() {
		return delegate;
	}

	@Override
	public String getMti() {
		try {
			return delegate.getMTI();
		} catch (org.jpos.iso.ISOException e) {
			throw new RuntimeException("获取 MTI 失败", e);
		}
	}

	@Override
	public void setMti(String mti) {
		try {
			delegate.setMTI(mti);
		} catch (org.jpos.iso.ISOException e) {
			throw new RuntimeException("设置 MTI 失败", e);
		}
	}

	@Override
	public boolean hasField(int field) {
		return delegate.hasField(field);
	}

	@Override
	public String getField(int field) {
		return delegate.getString(field);
	}

	@Override
	public void setField(int field, String value) {
		try {
			delegate.set(field, value);
		} catch (org.jpos.iso.ISOException e) {
			throw new RuntimeException("设置字段[" + field + "]失败", e);
		}
	}

	@Override
	public void setField(int field, byte[] value) {
		try {
			delegate.set(field, value);
		} catch (org.jpos.iso.ISOException e) {
			throw new RuntimeException("设置字段[" + field + "]失败", e);
		}
	}

	@Override
	public void unset(int field) {
		delegate.unset(field);
	}

	@Override
	public void unset(int[] fields) {
		delegate.unset(fields);
	}
}
