package com.linkpay.type;

/**
 * POS 交易类型的统一枚举定义。
 *
 * <p>
 * 用于收敛原本散落在 {@code TypeFactory} 与 {@code PosFilter.typeMemo}
 * 两处几乎相同的 if/else 交易类型识别逻辑，作为单一事实来源（Single Source of Truth）。
 * </p>
 *
 * <p>
 * 每个枚举项承载：
 * <ul>
 * <li>{@code code}：业务处理代码（如 {@code 0200000000}），与 {@link Type#getCode()} 保持一致，
 *     该值被 {@code txnmgr.xml} 的 TypeSelector 用做路由 group 的 key，<b>不可随意变更</b>；</li>
 * <li>{@code i18nKey}：交易类型中文/英文说明在 i18n 资源文件中的 key；</li>
 * <li>语义标志（payment / qrcode / void / refund / reversal / query ...）；</li>
 * <li>{@code requiredFields}：该交易必填的域集合。</li>
 * </ul>
 * </p>
 *
 * <p>
 * 如何从一条报文识别出具体交易类型（MTI / field3 / field25 / field60 等多条件判断），
 * 由 {@link TxnTypeMatcher} 统一负责，本枚举只承载元数据和语义，不掺入识别细节。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public enum TxnType {

	/** 刷卡消费 */
	SALE("0200000000", "txn.type.sale", true, false, false, false, false, false,
			new int[] { 0, 3, 4, 11, 22, 25, 41, 42, 46, 49, 60, 64 }),

	/** 聚合支付消费（扫码/条码） */
	QRCODE_PAY("0200690000", "txn.type.qrcode.sale", true, true, false, false, false, false,
			new int[] { 0, 3, 4, 11, 22, 25, 41, 42, 49, 51, 60, 62, 64 }),

	/** 聚合支付查询 */
	QRCODE_QUERY("0200700000", "txn.type.qrcode.query", true, true, false, false, false, true,
			new int[] { 0, 3, 11, 41, 42, 51, 60, 61, 64 }),

	/** 消费撤销 */
	VOID("0200200000", "txn.type.void", true, false, true, false, false, false,
			new int[] { 0, 3, 4, 11, 22, 25, 37, 41, 42, 49, 60, 61, 62, 64 }),

	/** 退货 */
	REFUND("0220200000", "txn.type.refund", true, false, false, true, false, false,
			new int[] { 0, 3, 4, 11, 22, 25, 37, 41, 42, 49, 60, 61, 62, 64 }),

	/** 消费冲正 */
	SALE_REVERSAL("0400000000", "txn.type.sale.reversal", true, false, false, false, true, false,
			new int[] { 0, 3, 4, 11, 22, 25, 39, 41, 42, 49, 60, 64 }),

	/** 撤销冲正 */
	VOID_REVERSAL("0400200000", "txn.type.void.reversal", true, false, false, false, true, false,
			new int[] { 0, 3, 4, 11, 22, 25, 37, 39, 41, 42, 49, 60, 61, 64 }),

	/** 签到 */
	SIGN_IN("0800004", "txn.type.sign.in", false, false, false, false, false, false,
			new int[] { 0, 11, 41, 42, 46, 51, 60, 63 }),

	/** 签退 */
	SIGN_OUT("0820002", "txn.type.sign.out", false, false, false, false, false, false,
			new int[] { 0, 11, 41, 42, 60 }),

	/** 线路检测 */
	LINE_CHECK("0820301", "txn.type.line.check", false, false, false, false, false, false,
			new int[] { 0, 11, 41, 42, 60 }),

	/** 主密钥下载 */
	KEY_DOWN("0800410", "txn.type.master.key.download", false, false, false, false, false, false,
			new int[] { 0, 41, 42, 51, 60, 62 }),

	/** 交易地址查询 */
	ADDRESS("0800510", "txn.type.address.query", false, false, false, false, false, false,
			new int[] { 0, 51, 60 }),

	/** 电子小票 */
	ELE_TICKET("0900", "txn.type.receipt", false, false, false, false, false, false,
			new int[] { 0, 37, 41, 51, 61 }),

	/** 电子签名上送 */
	ELE_SIGN("0920", "txn.type.signature.upload", false, false, false, false, false, false,
			new int[] { 0, 2, 4, 11, 15, 37, 41, 42, 51, 55, 60, 62, 64 }),

	/** 获取支付二维码 */
	QRCODE_GET("0940", "txn.type.qrcode.get", false, false, false, false, false, false,
			new int[] { 0, 37, 63 }),

	/** 商户管理 */
	MERCH_MNG("1900", "txn.type.merchant.manage", false, false, false, false, false, false,
			new int[] { 0, 41, 42, 51, 64 }),

	/** 未知交易类型 */
	UNKNOWN("0000000", "txn.type.unknown", false, false, false, false, false, false, new int[] {});

	/** 业务处理代码，与 txnmgr.xml 的 TypeSelector 路由 group 键一致 */
	private final String code;
	/** 交易类型说明在 i18n 资源文件中的 key */
	private final String i18nKey;
	/** 是否为金融交易（payment） */
	private final boolean payment;
	/** 是否为聚合支付（qrcode） */
	private final boolean qrcode;
	/** 是否为消费撤销 */
	private final boolean cnl;
	/** 是否为退货 */
	private final boolean refund;
	/** 是否为冲正 */
	private final boolean reversal;
	/** 是否为查询交易 */
	private final boolean query;
	/** 该交易必填的域集合 */
	private final int[] requiredFields;

	TxnType(String code, String i18nKey, boolean payment, boolean qrcode, boolean cnl, boolean refund,
			boolean reversal, boolean query, int[] requiredFields) {
		this.code = code;
		this.i18nKey = i18nKey;
		this.payment = payment;
		this.qrcode = qrcode;
		this.cnl = cnl;
		this.refund = refund;
		this.reversal = reversal;
		this.query = query;
		this.requiredFields = requiredFields;
	}

	public String getCode() {
		return code;
	}

	public String getI18nKey() {
		return i18nKey;
	}

	public boolean isPayment() {
		return payment;
	}

	public boolean isQrcode() {
		return qrcode;
	}

	/** 判断是否为消费（刷卡消费 + 聚合支付消费），不是聚合支付查询 */
	public boolean isSale() {
		return this == SALE || this == QRCODE_PAY;
	}

	/** 判断是否为刷卡消费 */
	public boolean isCardSale() {
		return this == SALE;
	}

	/** 判断是否为聚合支付消费 */
	public boolean isQrSale() {
		return this == QRCODE_PAY;
	}

	public boolean isVoid() {
		return cnl;
	}

	public boolean isCardVoid() {
		return this == VOID;
	}

	public boolean isRefund() {
		return refund;
	}

	public boolean isCardRefund() {
		return this == REFUND;
	}

	public boolean isReversal() {
		return reversal;
	}

	public boolean isCardSaleReversal() {
		return this == SALE_REVERSAL;
	}

	public boolean isCardVoidReversal() {
		return this == VOID_REVERSAL;
	}

	public boolean isQuery() {
		return query;
	}

	/** 判断是否为电子小票或电子签名 */
	public boolean isEleSignOrTicket() {
		return this == ELE_TICKET || this == ELE_SIGN;
	}

	public int[] getRequiredFields() {
		return requiredFields;
	}

}
