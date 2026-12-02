package com.linkpay.finance.bean;

import com.linkpay.framework.bean.AbstractBean;

/**
 * @项目: framework
 * @说明: 卡BIN的实体<br/>
 * @作者: CHAN
 * @时间: 2024-01-08 09:52:49
 */
public class CardBinBean extends AbstractBean {

	/**
	 * 自增ID
	 */
	private int id;
	/**
	 * 卡BIN
	 */
	private String cardBin;
	/**
	 * 卡长度
	 */
	private int cardLength;
	/**
	 * 银行名称
	 */
	private String bankName;
	/**
	 * 卡类型<br/>
	 * 1-借记卡<br/>
	 * 2-贷记卡<br/>
	 * 3-准贷记卡<br/>
	 * 4-预付费卡
	 */
	private int cardType;
	/**
	 * 卡名称
	 */
	private String cardName;
	/**
	 * 总行联行号
	 */
	private String bankCode;
	/**
	 * 银行编码
	 */
	private String bankId;
	/**
	 * 银行英文缩写
	 */
	private String abbr;
	/**
	 * 卡所在地区
	 */
	private String area;
	/**
	 * 银行电话
	 */
	private String bankPhone;
	/**
	 * 银行网址
	 */
	private String bankUrl;
	/**
	 * 银行Logo
	 */
	private String bankLogo;
	/**
	 * 创建时间
	 */
	private String addTime;

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getCardBin() {
		return cardBin;
	}

	public void setCardBin(String cardBin) {
		this.cardBin = cardBin;
	}

	public int getCardLength() {
		return cardLength;
	}

	public void setCardLength(int cardLength) {
		this.cardLength = cardLength;
	}

	public String getBankName() {
		return bankName;
	}

	public void setBankName(String bankName) {
		this.bankName = bankName;
	}

	public int getCardType() {
		return cardType;
	}

	public void setCardType(int cardType) {
		this.cardType = cardType;
	}

	public String getCardName() {
		return cardName;
	}

	public void setCardName(String cardName) {
		this.cardName = cardName;
	}

	public String getBankCode() {
		return bankCode;
	}

	public void setBankCode(String bankCode) {
		this.bankCode = bankCode;
	}

	public String getBankId() {
		return bankId;
	}

	public void setBankId(String bankId) {
		this.bankId = bankId;
	}

	public String getAbbr() {
		return abbr;
	}

	public void setAbbr(String abbr) {
		this.abbr = abbr;
	}

	public String getArea() {
		return area;
	}

	public void setArea(String area) {
		this.area = area;
	}

	public String getBankPhone() {
		return bankPhone;
	}

	public void setBankPhone(String bankPhone) {
		this.bankPhone = bankPhone;
	}

	public String getBankUrl() {
		return bankUrl;
	}

	public void setBankUrl(String bankUrl) {
		this.bankUrl = bankUrl;
	}

	public String getBankLogo() {
		return bankLogo;
	}

	public void setBankLogo(String bankLogo) {
		this.bankLogo = bankLogo;
	}

	public String getAddTime() {
		return addTime;
	}

	public void setAddTime(String addTime) {
		this.addTime = addTime;
	}
}
