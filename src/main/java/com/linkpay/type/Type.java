package com.linkpay.type;

import com.linkpay.actor.valid.FieldActor;

/**
 * POS的交易类型（值对象快照）
 *
 * <p>
 * 本类作为交易类型的值对象，承载业务处理代码（code）、类型说明（name）与必填域（field），
 * 供 jpos 的 TypeSelector 路由及各 Actor 使用。
 * </p>
 *
 * <p>
 * 语义判断（isSale / isQrcode / isVoid ... ）统一委托给 {@link TxnType} 枚举，
 * 避免重复的 magic code 硬编码。识别逻辑见 {@link TxnTypeMatcher}。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-3 下午1:09:52
 */
public class Type {

	/**
	 * 业务处理代码
	 */
	private String code;
	/**
	 * 交易类型说明
	 */
	private String name;
	/**
	 * 必须的字段<br/>
	 * 后续会验证<br/>
	 *
	 * @see FieldActor#prepare(long, java.io.Serializable)
	 */
	private int[] field;
	/**
	 * 对应的交易类型枚举，承载语义判断
	 */
	private TxnType txnType;

	/**
	 * 构造方法
	 */
	public Type() {
		super();
	}

	/**
	 * 构造方法
	 */
	public Type(String code, String name, int[] field) {
		super();
		this.code = code;
		this.name = name;
		this.field = field;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public int[] getField() {
		return field;
	}

	public void setField(int[] field) {
		this.field = field;
	}

	/**
	 * 获取对应的交易类型枚举。
	 *
	 * <p>若尚未注入则按 code 尝试解析，保障兼容旧的仅传 code 的构造路径。</p>
	 *
	 * @return 交易类型枚举，永不返回 null
	 */
	public TxnType getTxnType() {
		if (txnType == null) {
			txnType = TxnTypeMatcher.resolveByCode(code);
		}
		return txnType;
	}

	/**
	 * 注入对应的交易类型枚举，并据此回填业务处理代码。
	 *
	 * @param txnType 交易类型枚举
	 */
	public void setTxnType(TxnType txnType) {
		this.txnType = txnType;
		if (txnType != null) {
			this.code = txnType.getCode();
		}
	}

	/**
	 * 判断是否属于聚合支付交易<br/>
	 * 包括聚合支付消费和聚合支付查询
	 *
	 * @return
	 */
	public boolean isQrcode() {
		return getTxnType().isQrcode();
	}

	/**
	 * 判断是否属于金融交易<br/>
	 * 包括刷卡消费、聚合支付消费和聚合支付查询
	 *
	 * @return
	 */
	public boolean isPayment() {
		return getTxnType().isPayment();
	}

	/**
	 * 判断是否属于查询交易<br/>
	 * 包括聚合支付查询
	 * @return
	 */
	public boolean isQuery() {
		return getTxnType().isQuery();
	}

	/**
	 * 判断是否属于消费交易<br/>
	 * 包括聚合支付消费和刷卡消费
	 * @return
	 */
	public boolean isSale() {
		return getTxnType().isSale();
	}

	public boolean isCardSale() {
		return getTxnType().isCardSale();
	}

	public boolean isQrSale() {
		return getTxnType().isQrSale();
	}

	/**
	 * 判断是否属于撤销交易<br/>
	 * 包括消费撤销
	 *
	 * @return
	 */
	public boolean isVoid() {
		return getTxnType().isVoid();
	}

	public boolean isCardVoid() {
		return getTxnType().isCardVoid();
	}

	public boolean isRefund() {
		return getTxnType().isRefund();
	}

	public boolean isCardRefund() {
		return getTxnType().isCardRefund();
	}

	/**
	 * 判断是否属于冲正交易<br/>
	 * 包括消费冲正和撤销冲正
	 *
	 * @return
	 */
	public boolean isReversal() {
		return getTxnType().isReversal();
	}

	public boolean isCardSaleReversal() {
		return getTxnType().isCardSaleReversal();
	}

	public boolean isCardVoidReversal() {
		return getTxnType().isCardVoidReversal();
	}

	/**
	 * 判断是否属于电子小票或者电子签名
	 *
	 * @return
	 */
	public boolean isEleSignOrTicket() {
		return getTxnType().isEleSignOrTicket();
	}

}
