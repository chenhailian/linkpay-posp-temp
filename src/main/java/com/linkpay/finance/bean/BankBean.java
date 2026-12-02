package com.linkpay.finance.bean;

import com.linkpay.framework.bean.AbstractBean;

/**
 * @项目: framework
 * @说明: 银行的实体<br/>
 * @作者: CHAN
 * @时间: 2024-01-09 13:49:15
 */
public class BankBean extends AbstractBean {
	/**
	 * 自增ID
	 */
	private int id;
	/**
	 * 联行号
	 */
	private String bankCode;
	/**
	 * 银行名称
	 */
	private String bankName;
	/**
	 * 省份
	 */
	private String province;
	/**
	 * 城市
	 */
	private String city;
	/**
	 * 地区代码
	 */
	private String areaCode;
	/**
	 * 总行联行号
	 */
	private String headBankCode;
	/**
	 * 总行名称
	 */
	private String headBankName;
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
	public String getBankCode() {
		return bankCode;
	}
	public void setBankCode(String bankCode) {
		this.bankCode = bankCode;
	}
	public String getBankName() {
		return bankName;
	}
	public void setBankName(String bankName) {
		this.bankName = bankName;
	}
	public String getProvince() {
		return province;
	}
	public void setProvince(String province) {
		this.province = province;
	}
	public String getCity() {
		return city;
	}
	public void setCity(String city) {
		this.city = city;
	}
	public String getAreaCode() {
		return areaCode;
	}
	public void setAreaCode(String areaCode) {
		this.areaCode = areaCode;
	}
	public String getHeadBankCode() {
		return headBankCode;
	}
	public void setHeadBankCode(String headBankCode) {
		this.headBankCode = headBankCode;
	}
	public String getHeadBankName() {
		return headBankName;
	}
	public void setHeadBankName(String headBankName) {
		this.headBankName = headBankName;
	}
	public String getAddTime() {
		return addTime;
	}
	public void setAddTime(String addTime) {
		this.addTime = addTime;
	}
}
