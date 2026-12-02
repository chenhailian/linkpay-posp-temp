package com.linkpay.channel.response;

import com.linkpay.channel.abs.ResponseEntity;

/**
 * 冲正交易返回的实体对象<br/>
 * 消费冲正和撤销冲正共用
 *
 * @project linkpay-posp
 * @author Richard CHAN
 * @date 2026-04-09
 */
public class ReversalResponseEntity extends ResponseEntity {

	/**
	 * 状态
	 */
	private String status;

	/**
	 * 版本信息
	 */
	private String version;

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getVersion() {
		return version;
	}

	public void setVersion(String version) {
		this.version = version;
	}
}
