package com.linkpay.finance.dao;

import org.apache.commons.logging.Log;

import com.linkpay.finance.bean.BankBean;
import com.linkpay.framework.dao.AbstractDao;

/**
 * @项目: framework
 * @说明: 银行的持久层<br/>
 * @作者: CHAN
 * @时间: 2024-01-09 13:49:15
 */
public class BankDao extends AbstractDao<BankBean> {

	/**
	 * 构造方法
	 */
	public BankDao(Log logger) {
		super(logger);
	}

}
