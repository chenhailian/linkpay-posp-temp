package com.linkpay.bank.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.logging.Log;

import com.linkpay.bank.bean.BankTransBean;
import com.linkpay.bank.dao.BankTransDao;
import com.linkpay.framework.service.AbstractService;

/**
 * @项目: pay_core
 * @说明: 交易流水的业务层<br/>
 * @作者: CHAN
 * @时间: 2024-06-23 18:26:04
 */
public class BankTransService extends AbstractService<BankTransBean, BankTransDao> {

	/**
	 * 构造方法
	 */
	public BankTransService(Log logger) {
		super(logger);
	}

	/**
	 * 更新渠道路由信息
	 *
	 * @param id
	 *            交易ID
	 * @param channelCode
	 *            渠道代码
	 * @param channelName
	 *            渠道名称
	 * @param channelMerchno
	 *            渠道商户号
	 * @param channelTermno
	 *            渠道终端号
	 * @return
	 * @throws SQLException
	 */
	public int updateChannelRoute(Integer id, String channelCode, String channelName, String deviceId, String userName, String password,
								  String mccCode, int merchMode, String channelMerchno, String channelTermno) throws SQLException {
		logger.info("ID[" + id + "] Update Channel Route[" + channelCode + "/" + channelName + "/" + channelMerchno + "/" + channelTermno + "]");
		int result = dao.updateChannelRoute(id, channelCode, channelName, deviceId,userName, password, mccCode, merchMode, channelMerchno, channelTermno);
		logger.info("Update Channel Route Successful[" + result + "]");
		return result;
	}


	/**
	 * 更新渠道流水号
	 *
	 * @param id
	 *            交易ID
	 * @param channelBatchno
	 *            渠道批次号
	 * @param channelTraceno
	 *            渠道流水号
	 * @return
	 * @throws SQLException
	 */
	public int updateChannelTraceno(Integer id, String channelBatchno, String channelTraceno) throws SQLException {
		logger.info("根据ID[" + id + "]设置渠道流水号[" + channelBatchno + "/" + channelTraceno + "]");
		int result = dao.updateChannelTraceno(id, channelBatchno, channelTraceno);
		logger.info("交易的渠道流水设置完毕[" + result + "]");
		return result;
	}

	/**
	 * 更新渠道参考号
	 *
	 * @param id
	 *            交易ID
	 * @param channelRefno
	 *            渠道参考号
	 * @return
	 * @throws SQLException
	 */
	public int updateChannelRefno(Integer id, String channelRefno) throws SQLException {
		logger.info("根据ID[" + id + "]设置渠道参考号[" + channelRefno + "]");
		int result = dao.updateChannelRefno(id, channelRefno);
		logger.info("交易的渠道参考号设置完毕[" + result + "]");
		return result;
	}

	/**
	 * 根据流水号获取信息
	 *
	 * @param merchno
	 *            商户号
	 * @param termno
	 *            终端号
	 * @param batchno
	 *            批次号
	 * @param traceno
	 *            流水号
	 * @return
	 * @throws SQLException
	 */
	public BankTransBean getByTraceno(String merchno, String termno, String batchno, String traceno) throws SQLException {
		logger.info("Query By TraceNo[" + merchno + "/" + termno + "/" + batchno + "/" + traceno + "]");
		BankTransBean bean = dao.getByTraceno(merchno, termno, batchno, traceno);
		logger.info(bean);
		return bean;
	}

	/**
	 * 根据参考号获取信息
	 *
	 * @param refno
	 *            参考号
	 * @return
	 * @throws SQLException
	 */
	public BankTransBean getByRefno(String refno) throws SQLException {
		logger.info("根据参考号[" + refno + "]查询交易信息");
		BankTransBean bean = dao.getByRefno(refno);
		logger.info(bean);
		return bean;
	}

	/**
	 * 统计当前卡号当日同一商户(deviceId)的交易累计笔数
	 *
	 * @param cardno    卡号
	 * @param deviceId  设备ID/商户号
	 * @param transDate 交易日期(yyyyMMdd)
	 * @return 交易累计笔数
	 * @throws SQLException
	 */
	public Integer countDailyTxnByCardAndDevice(String cardno, String deviceId, String transDate) throws SQLException {
		logger.info("统计卡号[" + cardno + "]当日[" + transDate + "]在商户[" + deviceId + "]的交易笔数");
		Integer count = dao.countDailyTxnByCardAndDevice(cardno, deviceId, transDate);
		logger.info("当日交易笔数：" + count);
		return count;
	}

	/**
	 * 统计当前卡号当月同一商户(deviceId)的交易累计笔数
	 *
	 * @param cardno      卡号
	 * @param deviceId    设备ID/商户号
	 * @param monthPrefix 月份前缀(YYYY-MM)
	 * @return 交易累计笔数
	 * @throws SQLException
	 */
	public Integer countMonthlyTxnByCardAndDevice(String cardno, String deviceId, String monthPrefix) throws SQLException {
		logger.info("统计卡号[" + cardno + "]当月[" + monthPrefix + "]在商户[" + deviceId + "]的交易笔数");
		Integer count = dao.countMonthlyTxnByCardAndDevice(cardno, deviceId, monthPrefix);
		logger.info("当月交易笔数：" + count);
		return count;
	}

	/**
	 * 获取当前卡号当日所有不同商户(deviceId)的最后交易记录
	 *
	 * @param cardno    卡号
	 * @param transDate 交易日期(YYYY-MM-DD)
	 * @return 最后交易记录列表
	 * @throws SQLException
	 */
	public List<BankTransBean> listLastTransByCardToday(String cardno, String transDate) throws SQLException {
		logger.info("查询卡号[" + cardno + "]当日[" + transDate + "]所有不同商户的最后交易记录");
		List<BankTransBean> list = dao.listLastTransByCardToday(cardno, transDate);
		logger.info("查询到交易记录数：" + (list != null ? list.size() : 0));
		return list;
	}

	/**
	 * 获取当前卡号当日已使用的所有商户(deviceId)列表
	 *
	 * @param cardno    卡号
	 * @param transDate 交易日期(YYYY-MM-DD)
	 * @return 已使用的deviceId列表
	 * @throws SQLException
	 */
	public List<String> listUsedDeviceIdsByCardToday(String cardno, String transDate) throws SQLException {
		logger.info("查询卡号[" + cardno + "]当日[" + transDate + "]已使用的所有商户");
		List<String> list = dao.listUsedDeviceIdsByCardToday(cardno, transDate);
		logger.info("查询到已使用的商户数：" + (list != null ? list.size() : 0));
		return list;
	}

	/**
	 * 批量统计当前卡号当日多个商户(deviceId)的交易累计笔数
	 *
	 * @param cardno     卡号
	 * @param deviceIds  设备ID集合
	 * @param transDate  交易日期(yyyyMMdd)
	 * @return Map<deviceId, count>
	 * @throws SQLException
	 */
	public Map<String, Integer> countDailyTxnByCardAndDevices(String cardno, Set<String> deviceIds, String transDate) throws SQLException {
		logger.info("批量统计卡号[" + cardno + "]当日[" + transDate + "]在" + deviceIds.size() + "个商户的交易笔数");
		Map<String, Integer> countMap = dao.countDailyTxnByCardAndDevices(cardno, deviceIds, transDate);
		logger.info("批量统计完成，有交易记录的商户数：" + (countMap != null ? countMap.size() : 0));
		return countMap;
	}

	/**
	 * 批量统计当前卡号当月多个商户(deviceId)的交易累计笔数
	 *
	 * @param cardno       卡号
	 * @param deviceIds    设备ID集合
	 * @param monthPrefix  月份前缀(YYYY-MM)
	 * @return Map<deviceId, count>
	 * @throws SQLException
	 */
	public Map<String, Integer> countMonthlyTxnByCardAndDevices(String cardno, Set<String> deviceIds, String monthPrefix) throws SQLException {
		logger.info("批量统计卡号[" + cardno + "]当月[" + monthPrefix + "]在" + deviceIds.size() + "个商户的交易笔数");
		Map<String, Integer> countMap = dao.countMonthlyTxnByCardAndDevices(cardno, deviceIds, monthPrefix);
		logger.info("批量统计完成，有交易记录的商户数：" + (countMap != null ? countMap.size() : 0));
		return countMap;
	}
}
