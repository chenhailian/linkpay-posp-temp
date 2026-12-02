package com.linkpay.channel.response;

import com.linkpay.channel.abs.ResponseEntity;

/**
 * 消费接口返回的实体对象
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-10-21 下午4:40:39
 */
public class QrcodeEntity extends ResponseEntity {
	/**
	 * 交易状态<br/>
	 * 1-处理中<br/>
	 * 2-支付成功<br/>
	 * 3-支付失败<br/>
	 */
	private int status;
	/**
	 * 51域DF03返回的电子签购单链接
	 */
	private String url;
	/**
	 * 二维码下载中的支付链接
	 */
	private String payUrl;
	/**
	 * 37域返回的参考号
	 */
	private String refno;
	/**
	 * 38域返回的授权号
	 */
	private String authno;
	/**
	 * 15域返回的清算日期
	 */
	private String settleDate;
	/**
	 * 51域DF03返回的订单号
	 */
	private String orderno;

	public int getStatus() {
		return status;
	}

	public void setStatus(int status) {
		this.status = status;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getPayUrl() {
		return payUrl;
	}

	public void setPayUrl(String payUrl) {
		this.payUrl = payUrl;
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
}
