package com.linkpay.term.service;

import java.sql.SQLException;
import java.util.List;

import org.apache.commons.logging.Log;

import com.linkpay.framework.service.AbstractService;
import com.linkpay.term.bean.TermInfoBean;
import com.linkpay.term.dao.TermInfoDao;

import com.alibaba.fastjson2.JSONObject;

/**
 * @项目: pay_boss
 * @说明: 终端的业务层<br/>
 * @作者: CHAN
 * @时间: 2024-05-29 08:11:22
 */
public class TermInfoService extends AbstractService<TermInfoBean, TermInfoDao> {

	/**
	 * 构造方法
	 */
	public TermInfoService(Log logger) {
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
		logger.info("根据终端ID[" + id + "]设置服务费状态[" + status + "/" + statusDesc + "]");
		int result = dao.updateFee(id, status, statusDesc);
		logger.info("服务费状态设置完毕[" + result + "]");
		return result;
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
	public int updateRemark(Integer id, JSONObject obj) throws SQLException {
		logger.info("Update Terminal Key By ID[" + id + "]");
		int result = dao.updateRemark(id, obj.toJSONString());
		logger.info("Updated Terminal Key[" + result + "]");
		return result;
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
	public List<TermInfoBean> listByTermno(String merchno, String termno) throws SQLException {
		logger.info("根据商户号[" + merchno + "]和终端号[" + termno + "]获取有效的终端信息");
		List<TermInfoBean> data = dao.listByTermno(merchno, termno);
		logger.info("查询到[" + data.size() + "]个终端信息");
		return data;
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
		logger.info("SN[" + serialno + "] Get Valid Information");
		List<TermInfoBean> data = dao.getBySerialno(serialno);
//		logger.info(bean);
		return data;
	}

}
