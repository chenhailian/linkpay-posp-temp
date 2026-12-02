package com.linkpay.type;

import java.util.EnumMap;
import java.util.Map;

/**
 * POS 交易必填域规格（单一事实来源）。
 *
 * <p>
 * 将「交易类型 → 必填域集合」的映射从 {@link TxnType} 枚举中剥离，独立维护：
 * {@link TxnType} 只承载交易类型的<b>身份与语义</b>（code / i18nKey / 语义标志），
 * 而「该交易必填哪些 POS 报文域」属于<b>校验规则</b>，随场景可能调整，故独立为规格类。
 * </p>
 *
 * <p>
 * 由 {@code FieldActor} 消费，用于校验 POS 上送报文的字段完整性。
 * 注意：这里定义的是<b>POS 侧统一规范</b>的必填域，与「各渠道私有报文域」无关——
 * 渠道域差异在各渠道 {@code buildByContext} 中自行处理。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public final class TxnFieldSpec {

	/** 交易类型 → 必填域集合 */
	private static final Map<TxnType, int[]> REQUIRED_FIELDS = new EnumMap<TxnType, int[]>(TxnType.class);

	static {
		REQUIRED_FIELDS.put(TxnType.SALE,
				new int[] { 0, 3, 4, 11, 22, 25, 41, 42, 46, 49, 60, 64 });
		REQUIRED_FIELDS.put(TxnType.QRCODE_PAY,
				new int[] { 0, 3, 4, 11, 22, 25, 41, 42, 49, 51, 60, 62, 64 });
		REQUIRED_FIELDS.put(TxnType.QRCODE_QUERY,
				new int[] { 0, 3, 11, 41, 42, 51, 60, 61, 64 });
		REQUIRED_FIELDS.put(TxnType.VOID,
				new int[] { 0, 3, 4, 11, 22, 25, 37, 41, 42, 49, 60, 61, 62, 64 });
		REQUIRED_FIELDS.put(TxnType.REFUND,
				new int[] { 0, 3, 4, 11, 22, 25, 37, 41, 42, 49, 60, 61, 62, 64 });
		REQUIRED_FIELDS.put(TxnType.SALE_REVERSAL,
				new int[] { 0, 3, 4, 11, 22, 25, 39, 41, 42, 49, 60, 64 });
		REQUIRED_FIELDS.put(TxnType.VOID_REVERSAL,
				new int[] { 0, 3, 4, 11, 22, 25, 37, 39, 41, 42, 49, 60, 61, 64 });
		REQUIRED_FIELDS.put(TxnType.SIGN_IN,
				new int[] { 0, 11, 41, 42, 46, 51, 60, 63 });
		REQUIRED_FIELDS.put(TxnType.SIGN_OUT,
				new int[] { 0, 11, 41, 42, 60 });
		REQUIRED_FIELDS.put(TxnType.LINE_CHECK,
				new int[] { 0, 11, 41, 42, 60 });
		REQUIRED_FIELDS.put(TxnType.KEY_DOWN,
				new int[] { 0, 41, 42, 51, 60, 62 });
		REQUIRED_FIELDS.put(TxnType.ADDRESS,
				new int[] { 0, 51, 60 });
		REQUIRED_FIELDS.put(TxnType.ELE_TICKET,
				new int[] { 0, 37, 41, 51, 61 });
		REQUIRED_FIELDS.put(TxnType.ELE_SIGN,
				new int[] { 0, 2, 4, 11, 15, 37, 41, 42, 51, 55, 60, 62, 64 });
		REQUIRED_FIELDS.put(TxnType.QRCODE_GET,
				new int[] { 0, 37, 63 });
		REQUIRED_FIELDS.put(TxnType.MERCH_MNG,
				new int[] { 0, 41, 42, 51, 64 });
		REQUIRED_FIELDS.put(TxnType.UNKNOWN,
				new int[] {});
	}

	private TxnFieldSpec() {
	}

	/**
	 * 获取某交易类型的必填域集合。
	 *
	 * @param txnType 交易类型
	 * @return 必填域数组，未定义返回空数组
	 */
	public static int[] requiredFields(TxnType txnType) {
		int[] fields = REQUIRED_FIELDS.get(txnType);
		return fields == null ? new int[0] : fields;
	}

}
