package com.linkpay.term.bean;

import java.math.BigDecimal;

import com.linkpay.framework.bean.AbstractBean;

/**
 * @项目: pay_boss
 * @说明: 终端的实体<br/>
 * @作者: Richard CHAN
 * @时间: 2024-05-29 08:11:22
 */
public class TermInfoBean extends AbstractBean {
	/**
	 * 自增ID
	 */
	private int id;
	/**
	 * 商户是否启用
	 */
	private int merchEnable;
	/**
	 * 机构号
	 */
	private String branchno;
	/**
	 * 机构名称
	 */
	private String branchName;
	/**
	 * 终端类型<br/>
	 * 3-码牌
	 */
	private int termType;
	/**
	 * 厂商代码
	 */
	private String firmCode;
	/**
	 * 设备型号
	 */
	private String modelCode;
	/**
	 * 设备号
	 */
	private String serialno;
	/**
	 * 设备状态<br/>
	 * 1-启用<br/>
	 * 2-禁用
	 */
	private int status;
	/**
	 * 分配状态<br/>
	 * 1-已分配<br/>
	 * 2-未分配
	 */
	private int assignStatus;
	/**
	 * 代理商号
	 */
	private String agentno;
	/**
	 * 代理商名称
	 */
	private String agentName;
	/**
	 * 绑定状态<br/>
	 * 1-已绑定<br/>
	 * 2-未绑定
	 */
	private int bindStatus;
	/**
	 * 绑定时间
	 */
	private String bindTime;


	/**
	 * 商户模式
	 * 1-TX商户
	 * 2-真实商户
	 */
	private int merchMode;
	/**
	 * 商户号
	 */
	private String merchno;
	/**
	 * 商户名称
	 */
	private String merchName;
	/**
	 * 终端号
	 */
	private String termno;
	/**
	 * 服务费
	 */
	private BigDecimal fee;
	/**
	 * 缴费状态<br/>
	 * 1-无需服务费<br/>
	 * 2-待收取<br/>
	 * 3-已收取<br/>
	 */
	private int feeStatus;
	/**
	 * 缴费状态说明
	 */
	private String feeStatusDesc;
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

	public int getMerchEnable() {
		return merchEnable;
	}
	public void setMerchEnable(int merchEnable) {
		this.merchEnable = merchEnable;
	}
	public String getBranchno() {

		return branchno;
	}

	public void setBranchno(String branchno) {
		this.branchno = branchno;
	}

	public String getBranchName() {
		return branchName;
	}

	public void setBranchName(String branchName) {
		this.branchName = branchName;
	}

	public int getTermType() {
		return termType;
	}

	public void setTermType(int termType) {
		this.termType = termType;
	}

	public String getFirmCode2() {
		return firmCode;
	}

	public void setFirmCode(String firmCode) {
		this.firmCode = firmCode;
	}

	public String getModelCode() {
		return modelCode;
	}

	public void setModelCode(String modelCode) {
		this.modelCode = modelCode;
	}

	public String getSerialno() {
		return serialno;
	}

	public void setSerialno(String serialno) {
		this.serialno = serialno;
	}

	public int getStatus() {
		return status;
	}

	public void setStatus(int status) {
		this.status = status;
	}

	public int getAssignStatus() {
		return assignStatus;
	}

	public void setAssignStatus(int assignStatus) {
		this.assignStatus = assignStatus;
	}

	public String getAgentno() {
		return agentno;
	}

	public void setAgentno(String agentno) {
		this.agentno = agentno;
	}

	public String getAgentName() {
		return agentName;
	}

	public void setAgentName(String agentName) {
		this.agentName = agentName;
	}

	public int getBindStatus() {
		return bindStatus;
	}

	public void setBindStatus(int bindStatus) {
		this.bindStatus = bindStatus;
	}

	public String getBindTime() {
		return bindTime;
	}

	public void setBindTime(String bindTime) {
		this.bindTime = bindTime;
	}

	public int getMerchMode() {
		return merchMode;
	}

	public void setMerchMode(int merchMode) {
		this.merchMode = merchMode;
	}
	public String getMerchno() {
		return merchno;
	}

	public void setMerchno(String merchno) {
		this.merchno = merchno;
	}

	public String getMerchName() {
		return merchName;
	}

	public void setMerchName(String merchName) {
		this.merchName = merchName;
	}

	public String getTermno() {
		return termno;
	}

	public void setTermno(String termno) {
		this.termno = termno;
	}

	public BigDecimal getFee() {
		return fee;
	}

	public void setFee(BigDecimal fee) {
		this.fee = fee;
	}

	public int getFeeStatus() {
		return feeStatus;
	}

	public void setFeeStatus(int feeStatus) {
		this.feeStatus = feeStatus;
	}

	public String getFeeStatusDesc() {
		return feeStatusDesc;
	}

	public void setFeeStatusDesc(String feeStatusDesc) {
		this.feeStatusDesc = feeStatusDesc;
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
