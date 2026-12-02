package com.linkpay.bank.bean;

import com.linkpay.framework.bean.AbstractBean;

/**
 * @项目: pay_core
 * @说明: 银行卡渠道的实体<br/>
 * @作者: CHAN
 * @时间: 2024-05-19 14:40:18
 */
public class BankChannelBean extends AbstractBean {
	/**
	 * 自增ID
	 */
	private int id;
	/**
	 * 应用代码
	 */
	private String appCode;
	/**
	 * 渠道代码
	 */
	private String channelCode;
	/**
	 * 渠道名称
	 */
	private String channelName;
	/**
	 * 请求地址
	 */
	private String urlRequest;
	/**
	 * 状态<br/>
	 * 1-启用<br/>
	 * 2-禁用
	 */
	private int status;
	/**
	 * 支持的机构
	 */
	private String branch;
	/**
	 * 备注
	 */
	private String remark;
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

	public String getAppCode() {
		return appCode;
	}

	public void setAppCode(String appCode) {
		this.appCode = appCode;
	}

	public String getChannelCode() {
		return channelCode;
	}

	public void setChannelCode(String channelCode) {
		this.channelCode = channelCode;
	}

	public String getChannelName() {
		return channelName;
	}

	public void setChannelName(String channelName) {
		this.channelName = channelName;
	}

	public String getUrlRequest() {
		return urlRequest;
	}

	public void setUrlRequest(String urlRequest) {
		this.urlRequest = urlRequest;
	}

	public int getStatus() {
		return status;
	}

	public void setStatus(int status) {
		this.status = status;
	}

	public String getBranch() {
		return branch;
	}

	public void setBranch(String branch) {
		this.branch = branch;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public String getAddTime() {
		return addTime;
	}

	public void setAddTime(String addTime) {
		this.addTime = addTime;
	}
}
