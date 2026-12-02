package com.linkpay.framework.dao;

import org.apache.commons.logging.Log;

import com.linkpay.framework.bean.EmptyBean;

/**
 * @项目: framework
 * @说明: 空的DAO层<br/>
 *      用于无需连接数据库的Service类引用
 * @作者: CHAN
 * @时间: 2023-3-9 下午1:20:07
 *
 */
public class EmptyDao extends AbstractDao<EmptyBean> {

	/**
	 * 构造方法
	 */
	public EmptyDao(Log logger) {
		super(logger);
	}

}
