package com.linkpay.finance.service;

import java.sql.SQLException;

import org.apache.commons.logging.Log;

import com.linkpay.finance.bean.CardBinBean;
import com.linkpay.finance.dao.CardBinDao;
import com.linkpay.framework.service.AbstractService;

/**
 * @项目: framework
 * @说明: 卡BIN的业务层<br/>
 * @作者: CHAN
 * @时间: 2024-01-08 09:52:49
 */
public class CardBinService extends AbstractService<CardBinBean, CardBinDao> {

	/**
	 * 构造方法
	 */
	public CardBinService(Log logger) {
		super(logger);
	}

	/**
	 * 根据卡号获取卡BIN信息
	 *
	 * @param cardno
	 *            银行卡卡号
	 * @return
	 * @throws SQLException
	 */
	public CardBinBean getByCardno(String cardno) throws SQLException {
		logger.info("Get Card BIN List By Card No[" + cardno + "]");
		CardBinBean bean = dao.getByCardno(cardno);
		if (bean == null) {
			logger.warn("Can not find BIN List by Card No[" + cardno + "]");
		} else {
			logger.info(bean);
		}
		return bean;
	}
}
