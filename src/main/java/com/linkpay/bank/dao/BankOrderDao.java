package com.linkpay.bank.dao;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.logging.Log;

import com.linkpay.bank.bean.BankOrderBean;
import com.linkpay.framework.dao.AbstractDao;

/**
 * @项目: pay_core
 * @说明: 交易订单的持久层<br/>
 * @作者: CHAN
 * @时间: 2024-06-23 18:34:02
 */
public class BankOrderDao extends AbstractDao<BankOrderBean> {

	/**
	 * 构造方法
	 */
	public BankOrderDao(Log logger) {
		super(logger);
	}

	/**
	 * 设置交易的参考号
	 *
	 * @param id
	 *            流水ID
	 * @param refno
	 *            参考号
	 * @return
	 * @throws SQLException
	 */
	public int updateRefno(Integer id, String refno) throws SQLException {
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("id", id);
		param.put("refno", refno);
		return super.update("updateRefno", param);
	}

	/**
	 * 设置交易的商户信息
	 *
	 * @param id
	 *            订单ID
	 * @param branchno
	 *            机构号
	 * @param branchName
	 *            机构名称
	 * @param agentno
	 *            代理商号
	 * @param agentName
	 *            代理商名称
	 * @param merchno
	 *            商户号
	 * @param merchName
	 *            商户名称
	 * @param termno
	 *            终端号
	 * @return
	 * @throws SQLException
	 */
	public int updateMerchInfo(Integer id, String branchno, String branchName, String agentno, String agentName, String merchno, String merchName, String termno) throws SQLException {
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("id", id);
		param.put("branchno", branchno);
		param.put("branchName", branchName);
		param.put("agentno", agentno);
		param.put("agentName", agentName);
		param.put("merchno", merchno);
		param.put("merchName", merchName);
		param.put("termno", termno);
		return super.update("updateMerchInfo", param);
	}

	/**
	 * 设置交易的响应信息
	 *
	 * @param id
	 *            流水ID
	 * @param respCode
	 *            响应码
	 * @param respMsg
	 *            响应信息
	 * @return
	 * @throws SQLException
	 */
	public int updateResponse(Integer id, String respCode, String respMsg) throws SQLException {
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("id", id);
		param.put("respCode", respCode);
		param.put("respMsg", respMsg);
		return super.update("updateResponse", param);
	}

	/**
	 * 设置交易的备注信息
	 *
	 * @param id
	 *            流水ID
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
}
