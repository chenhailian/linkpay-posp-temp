package com.linkpay.type;

import com.linkpay.actor.valid.FieldActor;

/**
 * POS的交易类型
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
	 * 判断是否属于聚合支付交易<br/>
	 * 包括聚合支付消费和聚合支付查询
	 *
	 * @return
	 */
	public boolean isQrcode() {
		if ("0200690000".equals(code)) {
			return true;
		}
		if ("0200700000".equals(code)) {
			return true;
		}
		return false;
	}

	/**
	 * 判断是否属于金融交易<br/>
	 * 包括刷卡消费、聚合支付消费和聚合支付查询
	 *
	 * @return
	 */
	public boolean isPayment() {
		if ("0200690000".equals(code)) {
			return true;
		}
		if ("0200700000".equals(code)) {
			return true;
		}
		if ("0200000000".equals(code)) {
			return true;
		}
		return false;
	}

	/**
	 * 判断是否属于查询交易<br/>
	 * 包括聚合支付查询
	 * @return
	 */
	public boolean isQuery() {
		if ("0200700000".equals(code)) {
			return true;
		}
		return false;
	}

	/**
	 * 判断是否属于消费交易<br/>
	 * 包括聚合支付消费和刷卡消费
	 * @return
	 */
	public boolean isSale() {
		if (isCardSale()) {
			return true;
		}
		if (isQrSale()) {
			return true;
		}
		return false;
	}

	public boolean isCardSale() {
		if ("0200000000".equals(code)) {
			return true;
		}
		return false;
	}

	public boolean isQrSale() {
		if ("0200690000".equals(code)) {
			return true;
		}
		return false;
	}

	/**
	 * 判断是否属于撤销交易<br/>
	 * 包括消费撤销
	 *
	 * @return
	 */
	public boolean isVoid() {
		if (isCardVoid()) {
			return true;
		}
		return false;
	}
	public boolean isCardVoid() {
		if ("0200200000".equals(code)) {
			return true;
		}
		return false;
	}

	public boolean isRefund() {
		if (isCardRefund()) {
			return true;
		}
		return false;
	}
	public boolean isCardRefund() {
		if ("0220200000".equals(code)) {
			return true;
		}
		return false;
	}

	/**
	 * 判断是否属于冲正交易<br/>
	 * 包括消费冲正和撤销冲正
	 *
	 * @return
	 */
	public boolean isReversal() {
		if (isCardSaleReversal()) {
			return true;
		}
		if (isCardVoidReversal()) {
			return true;
		}
		return false;
	}

	public boolean isCardSaleReversal() {
		if ("0400000000".equals(code)) {
			return true;
		}
		return false;
	}

	public boolean isCardVoidReversal() {
		if ("0400200000".equals(code)) {
			return true;
		}
		return false;
	}

	/**
	 * 判断是否属于电子小票或者电子签名
	 *
	 * @return
	 */
	public boolean isEleSignOrTicket() {
		if ("0900".equals(code)) {
			return true;
		}
		if ("0920".equals(code)) {
			return true;
		}
		return false;
	}

}
