package com.linkpay.bank.dao;

import java.sql.SQLException;

import org.apache.commons.logging.Log;

import com.linkpay.bank.bean.BankChannelBean;
import com.linkpay.framework.dao.AbstractDao;

/**
 * @项目: pay_boss
 * @说明: 银行卡渠道的持久层<br/>
 * @作者: CHAN
 * @时间: 2024-05-19 14:40:18
 */
public class BankChannelDao extends AbstractDao<BankChannelBean> {

	/**
	 * 构造方法
	 */
	public BankChannelDao(Log logger) {
		super(logger);
	}

	/**
	 * 根据渠道代码获取渠道信息
	 *
	 * @param channelCode
	 *            渠道代码
	 */
	public BankChannelBean getByChannelCode(String channelCode) throws SQLException {
		return (BankChannelBean) super.get("getByChannelCode", channelCode);
	}

}
