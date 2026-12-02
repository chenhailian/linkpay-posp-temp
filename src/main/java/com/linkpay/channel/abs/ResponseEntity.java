package com.linkpay.channel.abs;

/**
 * 渠道响应的信息
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-10-21 下午4:57:52
 */
public class ResponseEntity {

	/**
	 * 39域的响应码
	 */
	private String respCode;
	/**
	 * 56域的错误信息
	 */
	private String message;

	public String getRespCode() {
		return respCode;
	}
	public void setRespCode(String respCode) {
		this.respCode = respCode;
	}
	public String getMessage() {
		return message;
	}
	public void setMessage(String message) {
		this.message = message;
	}
}
