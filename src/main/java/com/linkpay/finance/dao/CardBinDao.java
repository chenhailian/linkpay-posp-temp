package com.linkpay.finance.dao;

import java.sql.SQLException;

import org.apache.commons.logging.Log;

import com.linkpay.finance.bean.CardBinBean;
import com.linkpay.framework.dao.AbstractDao;

/**
 * @项目: framework
 * @说明: 卡BIN的持久层<br/>
 * @作者: CHAN
 * @时间: 2024-01-08 09:52:49
 */
public class CardBinDao extends AbstractDao<CardBinBean> {

	/**
	 * 构造方法
	 */
	public CardBinDao(Log logger) {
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
		return (CardBinBean) super.get("getByCardno", cardno);
	}
}
