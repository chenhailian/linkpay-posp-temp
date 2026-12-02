package com.linkpay.type;

/**
 * 交易类型识别结果。
 *
 * <p>
 * 除承载识别出的 {@link TxnType} 外，还为某些"业务处理代码相同、仅日志说明不同"的管理类
 * 报文（如黑名单下载、磁条参数下载等）提供 {@code i18nKeyOverride}，用于精确还原其说明文案。
 * </p>
 *
 * <p>
 * 当 {@code i18nKeyOverride} 为空时，说明文案取 {@code type.getI18nKey()}。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public class TxnTypeMatch {

	/** 识别出的交易类型 */
	private final TxnType type;
	/** 可选：覆盖交易说明的 i18n key（管理类下载等场景） */
	private final String i18nKeyOverride;

	public TxnTypeMatch(TxnType type) {
		this(type, null);
	}

	public TxnTypeMatch(TxnType type, String i18nKeyOverride) {
		this.type = type;
		this.i18nKeyOverride = i18nKeyOverride;
	}

	public TxnType getType() {
		return type;
	}

	public String getI18nKeyOverride() {
		return i18nKeyOverride;
	}

	/**
	 * 返回用于取出交易说明文案的 i18n key。
	 *
	 * @return 优先返回覆盖 key，否则返回 {@code type} 自身携带的 key
	 */
	public String getEffectiveI18nKey() {
		return i18nKeyOverride != null ? i18nKeyOverride : type.getI18nKey();
	}

}
