package com.linkpay.bank.service;

import java.sql.SQLException;

import org.apache.commons.logging.Log;

import com.linkpay.bank.bean.BankOrderBean;
import com.linkpay.bank.dao.BankOrderDao;
import com.linkpay.framework.service.AbstractService;
import com.linkpay.framework.util.StrUtil;
import com.linkpay.term.bean.TermInfoBean;

/**
 * @项目: pay_core
 * @说明: 交易订单的业务层<br/>
 * @作者: CHAN
 * @时间: 2024-06-23 18:34:02
 */
public class BankOrderService extends AbstractService<BankOrderBean, BankOrderDao> {

	/**
	 * 构造方法
	 */
	public BankOrderService(Log logger) {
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
		logger.info("ID[" + id + "]Set Transaction Reference No[" + refno + "]");
		int result = dao.updateRefno(id, refno);
		logger.info("Transaction Reference No Update OK[" + result + "]");
		return result;
	}

	/**
	 * 设置交易的商户信息
	 *
	 * @param id
	 *            订单ID
	 * @param term
	 *            终端信息
	 * @return
	 * @throws SQLException
	 */
	public int updateMerchInfo(Integer id, TermInfoBean term) throws SQLException {
		String branchno = term.getBranchno();
		String branchName = term.getBranchName();
		String agentno = term.getAgentno();
		String agentName = term.getAgentName();
		String merchno = term.getMerchno();
		String merchName = term.getMerchName();
		String termno = term.getTermno();
		logger.info("ID[" + id + "]Update Merchant Information[" + branchno + "/" + branchName + "/" + agentno + "/" + agentName + "/" + merchno + "/" + merchName + "/" + termno + "]");
		int result = dao.updateMerchInfo(id, branchno, branchName, agentno, agentName, merchno, merchName, termno);
		logger.info("Merchant Information Updated[" + result + "]");
		return result;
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
		int result = dao.updateResponse(id, respCode, respMsg);
		return result;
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
		if(StrUtil.isEmpty(remark)){
			logger.info("BankOrder Update Response Data By ID[" + id + "]");
		}else{
			logger.info("BankOrder Update Response Data By ID[" + id + "][Length:" + remark.length() + "]");
		}
		int result = dao.updateRemark(id, remark);
		logger.info("BankOrder Update Response Data Successful[" + result + "]");
		return result;
	}
}
