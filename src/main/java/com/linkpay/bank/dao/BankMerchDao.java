package com.linkpay.bank.dao;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;

import com.linkpay.bank.bean.BankMerchBean;
import com.linkpay.framework.dao.AbstractDao;

/**
 * @项目: pay_boss
 * @说明: 银行卡商户的持久层<br/>
 * @作者: CHAN
 * @时间: 2024-05-19 14:40:19
 */
public class BankMerchDao extends AbstractDao<BankMerchBean> {

	/**
	 * 构造方法
	 */
	public BankMerchDao(Log logger) {
		super(logger);
	}

	/**
	 * 根据终端ID设置渠道商户信息
	 *
	 * @param id
	 *            终端ID
	 * @param merchno
	 *            渠道商户号
	 * @param termno
	 *            渠道终端号
	 * @param merchName
	 *            渠道商户名称
	 * @return
	 * @throws SQLException
	 */
	public int updateMerchInfo(Integer id, String merchno, String termno, String merchName) throws SQLException {
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("id", id);
		param.put("merchno", merchno);
		param.put("termno", termno);
		param.put("merchName", merchName);
		return super.update("updateMerchInfo", param);
	}

	/**
	 * 根据终端ID设置终端备注信息
	 *
	 * @param id
	 *            终端ID
	 * @param remark
	 *            备注信息
	 * @return
	 * @throws SQLException
	 */
	public int updateRemark(Integer id, String remark) throws SQLException {
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("id", id);
		param.put("remark", remark);
		return super.update("updateRemark", param);
	}

	/**
	 * 根据平台商户号和终端号查询信息
	 *
	 * @param merchno
	 *            平台商户号
	 * @param termno
	 *            平台终端号
	 * @return
	 * @throws SQLException
	 */
	@SuppressWarnings("unchecked")
	public List<BankMerchBean> listByPlatformTermno(String merchno, String termno) throws SQLException {
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("merchno", merchno);
		param.put("termno", termno);
		return (List<BankMerchBean>) super.list("listByPlatformTermno", param);
	}

	/**
	 * 根据渠道商户号和终端号查询信息
	 *
	 * @param merchno
	 *            渠道商户号
	 * @param termno
	 *            渠道终端号
	 * @return
	 * @throws SQLException
	 */
	public BankMerchBean getByChannelTermno(String merchno, String termno) throws SQLException {
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("merchno", merchno);
		param.put("termno", termno);
		return (BankMerchBean) super.get("getByChannelTermno", param);
	}

}
