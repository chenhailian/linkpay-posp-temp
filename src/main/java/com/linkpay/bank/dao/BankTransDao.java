package com.linkpay.bank.dao;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.logging.Log;

import com.linkpay.bank.bean.BankTransBean;
import com.linkpay.framework.dao.AbstractDao;

/**
 * @项目: pay_core
 * @说明: 交易流水的持久层<br/>
 * @作者: CHAN
 * @时间: 2024-06-23 18:26:04
 */
public class BankTransDao extends AbstractDao<BankTransBean> {

	/**
	 * 构造方法
	 */
	public BankTransDao(Log logger) {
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
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("id", id);
		param.put("channelCode", channelCode);
		param.put("channelName", channelName);
		param.put("deviceId", deviceId);
		param.put("username", userName);
		param.put("password", password);
		param.put("mccCode", mccCode);
		param.put("merchMode", merchMode);
		param.put("channelMerchno", channelMerchno);
		param.put("channelTermno", channelTermno);
		return super.update("updateChannelRoute", param);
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
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("id", id);
		param.put("channelBatchno", channelBatchno);
		param.put("channelTraceno", channelTraceno);
		return super.update("updateChannelTraceno", param);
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
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("id", id);
		param.put("channelRefno", channelRefno);
		return super.update("updateChannelRefno", param);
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
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("merchno", merchno);
		param.put("termno", termno);
		param.put("batchno", batchno);
		param.put("traceno", traceno);
		return (BankTransBean) super.get("getByTraceno", param);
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
		return (BankTransBean) super.get("getByRefno", refno);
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
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("cardno", cardno);
		param.put("deviceId", deviceId);
		param.put("transDate", transDate);
		return (Integer) super.get("countDailyTxnByCardAndDevice", param);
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
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("cardno", cardno);
		param.put("deviceId", deviceId);
		param.put("monthPrefix", monthPrefix);
		return (Integer) super.get("countMonthlyTxnByCardAndDevice", param);
	}

	/**
	 * 获取当前卡号当日所有不同商户(deviceId)的最后交易记录
	 *
	 * @param cardno    卡号
	 * @param transDate 交易日期(YYYY-MM-DD)
	 * @return 最后交易记录列表
	 * @throws SQLException
	 */
	@SuppressWarnings("unchecked")
	public List<BankTransBean> listLastTransByCardToday(String cardno, String transDate) throws SQLException {
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("cardno", cardno);
		param.put("transDate", transDate);
		return (List<BankTransBean>) super.list("listLastTransByCardToday", param);
	}

	/**
	 * 获取当前卡号当日已使用的所有商户(deviceId)列表
	 *
	 * @param cardno    卡号
	 * @param transDate 交易日期(YYYY-MM-DD)
	 * @return 已使用的deviceId列表
	 * @throws SQLException
	 */
	@SuppressWarnings("unchecked")
	public List<String> listUsedDeviceIdsByCardToday(String cardno, String transDate) throws SQLException {
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("cardno", cardno);
		param.put("transDate", transDate);
		return (List<String>) super.list("listUsedDeviceIdsByCardToday", param);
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
	@SuppressWarnings("unchecked")
	public Map<String, Integer> countDailyTxnByCardAndDevices(String cardno, Set<String> deviceIds, String transDate) throws SQLException {
		if (deviceIds == null || deviceIds.isEmpty()) {
			return new HashMap<>();
		}
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("cardno", cardno);
		param.put("deviceIds", deviceIds);
		param.put("transDate", transDate);
		// 返回 List<Map> 结构: [{deviceId: "xxx", count: 5}, ...]
		List<Map<String, Object>> resultList = (List<Map<String, Object>>) super.list("countDailyTxnByCardAndDevices", param);

		// 转换为 Map<String, Integer>
		Map<String, Integer> countMap = new HashMap<>();
		if (resultList != null) {
			for (Map<String, Object> row : resultList) {
				String deviceId = (String) row.get("deviceId");
				Object countObj = row.get("count");
				if (deviceId != null && countObj != null) {
					// MySQL COUNT() 返回 Long 类型，需要转换为 Integer
					Integer count = countObj instanceof Long
							? ((Long) countObj).intValue()
							: (Integer) countObj;
					countMap.put(deviceId, count);
				}
			}
		}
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
	@SuppressWarnings("unchecked")
	public Map<String, Integer> countMonthlyTxnByCardAndDevices(String cardno, Set<String> deviceIds, String monthPrefix) throws SQLException {
		if (deviceIds == null || deviceIds.isEmpty()) {
			return new HashMap<>();
		}
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("cardno", cardno);
		param.put("deviceIds", deviceIds);
		param.put("monthPrefix", monthPrefix);
		// 返回 List<Map> 结构: [{deviceId: "xxx", count: 5}, ...]
		List<Map<String, Object>> resultList = (List<Map<String, Object>>) super.list("countMonthlyTxnByCardAndDevices", param);

		// 转换为 Map<String, Integer>
		Map<String, Integer> countMap = new HashMap<>();
		if (resultList != null) {
			for (Map<String, Object> row : resultList) {
				String deviceId = (String) row.get("deviceId");
				Object countObj = row.get("count");
				if (deviceId != null && countObj != null) {
					// MySQL COUNT() 返回 Long 类型，需要转换为 Integer
					Integer count = countObj instanceof Long
							? ((Long) countObj).intValue()
							: (Integer) countObj;
					countMap.put(deviceId, count);
				}
			}
		}
		return countMap;
	}
}
