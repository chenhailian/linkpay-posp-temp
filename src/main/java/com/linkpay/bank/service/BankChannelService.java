package com.linkpay.bank.service;

import java.sql.SQLException;

import org.apache.commons.logging.Log;

import com.linkpay.bank.bean.BankChannelBean;
import com.linkpay.bank.dao.BankChannelDao;
import com.linkpay.framework.service.AbstractService;

/**
 * @项目: pay_boss
 * @说明: 银行卡渠道的业务层<br/>
 * @作者: CHAN
 * @时间: 2024-05-19 14:40:18
 */
public class BankChannelService extends AbstractService<BankChannelBean, BankChannelDao> {

	/**
	 * 构造方法
	 */
	public BankChannelService(Log logger) {
		super(logger);
	}

	/**
	 * 根据渠道代码获取渠道信息
	 *
	 * @param channelCode
	 *            渠道代码
	 */
	public BankChannelBean getByChannelCode(String channelCode) throws SQLException {
		logger.info("Query Channel Information By[" + channelCode + "]");
		BankChannelBean bean = dao.getByChannelCode(channelCode);
		logger.info(bean);
		return bean;
	}
}
