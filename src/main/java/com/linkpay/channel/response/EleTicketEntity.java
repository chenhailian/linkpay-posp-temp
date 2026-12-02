package com.linkpay.channel.response;

import com.linkpay.channel.abs.ResponseEntity;

/**
 * 电子小票接口返回的实体对象
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-10-21 下午4:40:39
 */
public class EleTicketEntity extends ResponseEntity {

	/**
	 * 电子小票的链接
	 */
	private String url;

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}
}
