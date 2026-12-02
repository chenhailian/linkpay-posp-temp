package com.linkpay.term.dao;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;

import com.linkpay.framework.dao.AbstractDao;
import com.linkpay.term.bean.TermInfoBean;

/**
 * @项目: pay_boss
 * @说明: 终端的持久层<br/>
 * @作者: CHAN
 * @时间: 2024-05-29 08:11:22
 */
public class TermInfoDao extends AbstractDao<TermInfoBean> {

	/**
	 * 构造方法
	 */
	public TermInfoDao(Log logger) {
		super(logger);
	}

	/**
	 * 设置服务费状态
	 *
	 * @param id
	 *            终端ID
	 * @param status
	 *            服务费状态
	 * @param statusDesc
	 *            服务费状态说明
	 * @return
	 * @throws SQLException
	 */
	public int updateFee(Integer id, Integer status, String statusDesc) throws SQLException {
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("id", id);
		param.put("status", status);
		param.put("statusDesc", statusDesc);
		return super.update("updateFee", param);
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
	 * 根据商户号和终端号查询信息
	 *
	 * @param merchno
	 *            商户号
	 * @param termno
	 *            终端号
	 * @return
	 * @throws SQLException
	 */
	@SuppressWarnings("unchecked")
	public List<TermInfoBean> listByTermno(String merchno, String termno) throws SQLException {
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("merchno", merchno);
		param.put("termno", termno);
		return (List<TermInfoBean>) super.list("listByTermno", param);
	}

	/**
	 * 根据机身号获取终端信息
	 *
	 * @param serialno
	 *            机身号
	 * @return
	 * @throws SQLException
	 */
	public List<TermInfoBean> getBySerialno(String serialno) throws SQLException {
		return (List<TermInfoBean>) super.list("getBySerialno", serialno);
	}

}
