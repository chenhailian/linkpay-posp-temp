package com.linkpay.bank.bean;

import com.linkpay.framework.bean.AbstractBean;

/**
 * @项目: pay_core
 * @说明: 交易订单的实体<br/>
 * @作者: CHAN
 * @时间: 2024-06-23 18:34:02
 */
public class BankOrderBean extends AbstractBean {
	/**
	 * 自增ID
	 */
	private int id;

	/**
	 * 机构号
	 */
	private String branchno;
	/**
	 * 机构名称
	 */
	private String branchName;
	/**
	 * 代理商号
	 */
	private String agentno;
	/**
	 * 代理商名称
	 */
	private String agentName;
	/**
	 * 商户号
	 */
	private String merchno;
	/**
	 * 商户名称
	 */
	private String merchName;
	/**
	 * 交易日期
	 */
	private String transDate;
	/**
	 * 交易时间
	 */
	private String transTime;
	/**
	 * 类型说明
	 */
	private String codeMemo;
	/**
	 * 终端号
	 */
	private String termno;
	/**
	 * 批次号
	 */
	private String batchno;
	/**
	 * 流水号
	 */
	private String traceno;
	/**
	 * 参考号
	 */
	private String refno;
	/**
	 * 机身号
	 */
	private String serialno;
	/**
	 * 交易地址
	 */
	private String address;
	/**
	 * 响应码
	 */
	private String respCode;
	/**
	 * 响应说明
	 */
	private String respMsg;
	/**
	 * 报文信息
	 */
	private String remark;

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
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

	public String getTransDate() {
		return transDate;
	}

	public void setTransDate(String transDate) {
		this.transDate = transDate;
	}

	public String getTransTime() {
		return transTime;
	}

	public void setTransTime(String transTime) {
		this.transTime = transTime;
	}

	public String getCodeMemo() {
		return codeMemo;
	}

	public void setCodeMemo(String codeMemo) {
		this.codeMemo = codeMemo;
	}

	public String getTermno() {
		return termno;
	}

	public void setTermno(String termno) {
		this.termno = termno;
	}

	public String getBatchno() {
		return batchno;
	}

	public void setBatchno(String batchno) {
		this.batchno = batchno;
	}

	public String getTraceno() {
		return traceno;
	}

	public void setTraceno(String traceno) {
		this.traceno = traceno;
	}

	public String getRefno() {
		return refno;
	}

	public void setRefno(String refno) {
		this.refno = refno;
	}

	public String getSerialno() {
		return serialno;
	}

	public void setSerialno(String serialno) {
		this.serialno = serialno;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getRespCode() {
		return respCode;
	}

	public void setRespCode(String respCode) {
		this.respCode = respCode;
	}

	public String getRespMsg() {
		return respMsg;
	}

	public void setRespMsg(String respMsg) {
		this.respMsg = respMsg;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}
}
