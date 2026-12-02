package com.linkpay.channel.response;

import com.linkpay.channel.abs.ResponseEntity;

/**
 * 撤销交易返回的实体对象
 *
 * @project linkpay-posp
 * @author Richard CHAN
 * @date 2026-04-09
 */
public class RefundResponseEntity extends ResponseEntity {

	/**
	 * 是否借记卡
	 */
	private boolean debitFlag;

	/**
	 * 卡有效期
	 */
	private String cardExpiryDate;

	/**
	 * 批次组
	 */
	private String batchGroup;

	/**
	 * 商户号
	 */
	private String mid;

	/**
	 * 终端号
	 */
	private String tid;

	/**
	 * 批次号
	 */
	private String batchNo;

	/**
	 * 票据号
	 */
	private String invoiceNo;

	/**
	 * 38域返回的授权号
	 */
	private String authNo;

	/**
	 * 37域返回的参考号
	 */
	private String refNo;

	/**
	 * 打印商户名称
	 */
	private String printMerchantName;

	/**
	 * 打印商户名地址1
	 */
	private String printMerchantAddress1;

	/**
	 * 打印商户地址2
	 */
	private String printMerchantAddress2;

	private String hostTime;

	/**
	 * 51域DF03返回的订单号
	 */
	private String orderNo;

	/**
	 * 系统日期
	 */
	private String hostDate;
	private String cardNo;

	private String cardholderName;

	private int cardType;

	private String settleDate;

	/**
	 * EMV响应数据（55域）
	 */
	private String emvData;

	public boolean isDebitFlag() {
		return debitFlag;
	}

	public void setDebitFlag(boolean debitFlag) {
		this.debitFlag = debitFlag;
	}

	public String getCardExpiryDate() {
		return cardExpiryDate;
	}

	public void setCardExpiryDate(String cardExpiryDate) {
		this.cardExpiryDate = cardExpiryDate;
	}

	public String getBatchGroup() {
		return batchGroup;
	}

	public void setBatchGroup(String batchGroup) {
		this.batchGroup = batchGroup;
	}

	public String getMid() {
		return mid;
	}

	public void setMid(String mid) {
		this.mid = mid;
	}

	public String getTid() {
		return tid;
	}

	public void setTid(String tid) {
		this.tid = tid;
	}

	public String getBatchNo() {
		return batchNo;
	}

	public void setBatchNo(String batchNo) {
		this.batchNo = batchNo;
	}

	public String getInvoiceNo() {
		return invoiceNo;
	}

	public void setInvoiceNo(String invoiceNo) {
		this.invoiceNo = invoiceNo;
	}


	public String getAuthNo() {
		return authNo;
	}

	public void setAuthNo(String authNo) {
		this.authNo = authNo;
	}

	public String getRefNo() {
		return refNo;
	}

	public void setRefNo(String refNo) {
		this.refNo = refNo;
	}

	public String getPrintMerchantName() {
		return printMerchantName;
	}

	public void setPrintMerchantName(String printMerchantName) {
		this.printMerchantName = printMerchantName;
	}

	public String getPrintMerchantAddress1() {
		return printMerchantAddress1;
	}

	public void setPrintMerchantAddress1(String printMerchantAddress1) {
		this.printMerchantAddress1 = printMerchantAddress1;
	}

	public String getPrintMerchantAddress2() {
		return printMerchantAddress2;
	}

	public void setPrintMerchantAddress2(String printMerchantAddress2) {
		this.printMerchantAddress2 = printMerchantAddress2;
	}

	public String getHostTime() {
		return hostTime;
	}

	public void setHostTime(String hostTime) {
		this.hostTime = hostTime;
	}

	public String getCardNo() {
		return cardNo;
	}

	public void setCardNo(String cardNo) {
		this.cardNo = cardNo;
	}

	public String getCardholderName() {
		return cardholderName;
	}

	public void setCardholderName(String cardholderName) {
		this.cardholderName = cardholderName;
	}

	public int getCardType() {
		return cardType;
	}

	public void setCardType(int cardType) {
		this.cardType = cardType;
	}

	public String getHostDate() {
		return hostDate;
	}

	public void setHostDate(String hostDate) {
		this.hostDate = hostDate;
	}

	public String getOrderNo() {
		return orderNo;
	}

	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
	}

	public String getSettleDate() {
		return settleDate;
	}
	public void setSettleDate(String settleDate) {
		this.settleDate = settleDate;
	}
	public String getEmvData() {
		return emvData;
	}
	public void setEmvData(String emvData) {
		this.emvData = emvData;
	}
}
