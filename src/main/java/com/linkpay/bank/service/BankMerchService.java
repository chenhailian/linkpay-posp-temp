package com.linkpay.bank.service;

import java.sql.SQLException;
import java.util.List;

import org.apache.commons.logging.Log;

import com.linkpay.bank.bean.BankMerchBean;
import com.linkpay.bank.dao.BankMerchDao;
import com.linkpay.framework.service.AbstractService;

import com.alibaba.fastjson2.JSONObject;

/**
 * @项目: pay_boss
 * @说明: 银行卡商户的业务层<br/>
 * @作者: CHAN
 * @时间: 2024-05-19 14:40:19
 */
public class BankMerchService extends AbstractService<BankMerchBean, BankMerchDao> {

	/**
	 * 构造方法
	 */
	public BankMerchService(Log logger) {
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
		logger.info("根据终端ID[" + id + "]设置渠道商户信息[" + merchno + "/" + termno + "/" + merchName + "]");
		int result = dao.updateMerchInfo(id, merchno, termno, merchName);
		logger.info("渠道商户设置完毕[" + result + "]");
		return result;
	}

	/**
	 * 根据终端ID设置终端备注信息
	 *
	 * @param id
	 *            终端ID
	 * @param obj
	 *            备注信息
	 * @return
	 * @throws SQLException
	 */
	public int updateRemark(Integer id, JSONObject obj) throws SQLException {
		logger.info("Update Merch Key Information By "+ "ID[" + id + "]");
		int result = dao.updateRemark(id, obj.toJSONString());
		logger.info("Update Merch Key Information Successful[" + result + "]");
		return result;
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
	public List<BankMerchBean> listByPlatformTermno(String merchno, String termno) throws SQLException {
		logger.info("Query Channel Merch Information By MerchID [" + merchno + "] And TermianlID[" + termno + "]");
		List<BankMerchBean> data = dao.listByPlatformTermno(merchno, termno);
		logger.info("Query List Number [" + data.size() + "]");
		return data;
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
		logger.info("根据渠道商户号[" + merchno + "]和终端号[" + termno + "]获取渠道终端信息");
		BankMerchBean bean = dao.getByChannelTermno(merchno, termno);
		//logger.info(bean);
		return bean;
	}
}
