package com.linkpay.bank.bean;

import java.math.BigDecimal;

import com.linkpay.framework.bean.AbstractBean;

/**
 * @项目: pay_core
 * @说明: 交易流水的实体<br/>
 * @作者: CHAN
 * @时间: 2024-06-23 18:26:04
 */
public class BankTransBean extends AbstractBean {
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
	 * 输入方式<br/>
	 * 11-磁条刷卡<br/>
	 * 21-芯片刷卡<br/>
	 * 22-芯片插卡<br/>
	 * 23-芯片挥卡
	 */
	private int inputType;
	/**
	 * 批次号
	 */
	private String batchno;
	/**
	 * 流水号
	 */
	private String traceno;
	/**
	 * 交易金额
	 */
	private BigDecimal amount;
	/**
	 * 卡号
	 */
	private String cardno;
	/**
	 * 卡类型<br/>
	 * 1-借记卡<br/>
	 * 2-信用卡<br/>
	 * 3-准贷记卡<br/>
	 * 4-预付费卡
	 */
	private int cardType;
	/**
	 * 发卡行编号
	 */
	private String bankCode;
	/**
	 * 发卡行名称
	 */
	private String bankName;
	/**
	 * 参考号
	 */
	private String refno;
	/**
	 * 授权号
	 */
	private String authno;
	/**
	 * 机身号
	 */
	private String serialno;
	/**
	 * 交易地址
	 */
	private String address;
	/**
	 * 交易状态<br/>
	 * 1-处理中<br/>
	 * 2-交易成功<br/>
	 * 3-交易失败
	 */
	private int status;
	/**
	 * 响应码
	 */
	private String respCode;
	/**
	 * 响应说明
	 */
	private String respMsg;
	/**
	 * 渠道代码
	 */
	private String deviceId;

	/**
	 * 用户名称
	 */
	private String username;

	/**
	 * 密码
	 */
	private String password;
	/**
	 * 渠道代码
	 */
	private String channelCode;
	/**
	 * 渠道名称
	 */
	private String channelName;
	/**
	 * 渠道商户号
	 */
	private String channelMerchno;
	/**
	 * 渠道终端号
	 */
	private String channelTermno;
	/**
	 * 渠道批次号
	 */
	private String channelBatchno;
	/**
	 * 渠道流水号
	 */
	private String channelTraceno;
	/**
	 * 渠道参考号
	 */
	private String channelRefno;
	/**
	 * 交易日期
	 */
	private String channelTransDate;
	/**
	 * 交易时间
	 */
	private String channelTransTime;
	/**
	 * 清算日期
	 */
	private String settleDate;
	/**
	 * 订单号
	 */
	private String orderno;
	/**
	 * 签购单地址
	 */
	private String ticketUrl;
	/**
	 * 支付链接
	 */
	private String payUrl;
	/**
	 * MCC码
	 */
	private String mccCode;

	/**
	 * 商户模式
	 * @return
	 */
	private int merchMode;
	public int getMerchMode() {
		return merchMode;
	}

	public void setMerchMode(int merchMode) {
		this.merchMode = merchMode;
	}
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

	public int getInputType() {
		return inputType;
	}

	public void setInputType(int inputType) {
		this.inputType = inputType;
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

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public String getCardno() {
		return cardno;
	}

	public void setCardno(String cardno) {
		this.cardno = cardno;
	}

	public int getCardType() {
		return cardType;
	}

	public void setCardType(int cardType) {
		this.cardType = cardType;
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

	public String getRefno() {
		return refno;
	}

	public void setRefno(String refno) {
		this.refno = refno;
	}

	public String getAuthno() {
		return authno;
	}

	public void setAuthno(String authno) {
		this.authno = authno;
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

	public int getStatus() {
		return status;
	}

	public void setStatus(int status) {
		this.status = status;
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

	public String getDeviceId() {
		return deviceId;
	}

	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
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

	public String getChannelMerchno() {
		return channelMerchno;
	}

	public void setChannelMerchno(String channelMerchno) {
		this.channelMerchno = channelMerchno;
	}

	public String getChannelTermno() {
		return channelTermno;
	}

	public void setChannelTermno(String channelTermno) {
		this.channelTermno = channelTermno;
	}

	public String getChannelBatchno() {
		return channelBatchno;
	}

	public void setChannelBatchno(String channelBatchno) {
		this.channelBatchno = channelBatchno;
	}

	public String getChannelTraceno() {
		return channelTraceno;
	}

	public void setChannelTraceno(String channelTraceno) {
		this.channelTraceno = channelTraceno;
	}

	public String getChannelRefno() {
		return channelRefno;
	}

	public void setChannelRefno(String channelRefno) {
		this.channelRefno = channelRefno;
	}

	public String getChannelTransDate() {
		return channelTransDate;
	}

	public void setChannelTransDate(String channelTransDate) {
		this.channelTransDate = channelTransDate;
	}

	public String getChannelTransTime() {
		return channelTransTime;
	}

	public void setChannelTransTime(String channelTransTime) {
		this.channelTransTime = channelTransTime;
	}

	public String getSettleDate() {
		return settleDate;
	}

	public void setSettleDate(String settleDate) {
		this.settleDate = settleDate;
	}

	public String getOrderno() {
		return orderno;
	}

	public void setOrderno(String orderno) {
		this.orderno = orderno;
	}

	public String getTicketUrl() {
		return ticketUrl;
	}

	public void setTicketUrl(String ticketUrl) {
		this.ticketUrl = ticketUrl;
	}

	public String getPayUrl() {
		return payUrl;
	}

	public void setPayUrl(String payUrl) {
		this.payUrl = payUrl;
	}

	public String getMccCode() {
		return mccCode;
	}

	public void setMccCode(String mccCode) {
		this.mccCode = mccCode;
	}

}
