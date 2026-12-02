package com.linkpay.finance.service;

import org.apache.commons.logging.Log;

import com.linkpay.finance.bean.BankBean;
import com.linkpay.finance.dao.BankDao;
import com.linkpay.framework.service.AbstractService;

/**
 * @项目: framework
 * @说明: 银行的业务层<br/>
 * @作者: CHAN
 * @时间: 2024-01-09 13:49:15
 */
public class BankService extends AbstractService<BankBean, BankDao> {

	/**
	 * 构造方法
	 */
	public BankService(Log logger) {
		super(logger);
	}

}
