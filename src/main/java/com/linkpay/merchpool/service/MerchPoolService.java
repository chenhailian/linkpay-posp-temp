package com.linkpay.merchpool.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import com.linkpay.util.DateUtils;
import org.apache.commons.logging.Log;

import com.linkpay.framework.service.AbstractService;
import com.linkpay.merchpool.bean.MerchPoolBean;
import com.linkpay.merchpool.dao.MerchPoolDao;

/**
 * 商户池基础信息业务层
 *
 * @project linkpay-posp-merch-pool
 * @author CHAN
 * @date 2026-01-21
 */
public class MerchPoolService extends AbstractService<MerchPoolBean, MerchPoolDao> {

	/**
	 * 构造方法
	 */
	public MerchPoolService(Log logger) {
		super(logger);
	}

	/**
	 * 根据ID查询记录
	 *
	 * @param id 主键ID
	 * @return 商户池实体
	 * @throws SQLException
	 */
	public MerchPoolBean getById(Integer id) throws SQLException {
		logger.info("根据ID[" + id + "]查询商户池记录");
		MerchPoolBean bean = dao.getById(id);
		logger.info("查询结果：" + bean);
		return bean;
	}

	/**
	 * 根据deviceId查询记录
	 *
	 * @param deviceId 设备ID
	 * @return 商户池实体
	 * @throws SQLException
	 */
	public MerchPoolBean getByDeviceId(String deviceId) throws SQLException {
		logger.info("根据deviceId[" + deviceId + "]查询商户池记录");
		MerchPoolBean bean = dao.getByDeviceId(deviceId);
		logger.info("查询结果：" + bean);
		return bean;
	}

	/**
	 * 根据条件查询商户池列表（用于商户池匹配）
	 * @param channelCode   渠道代码
	 * @param provinceCode  省份代码
	 * @param cityCode      城市代码
	 * @param districtCode  地区代码
	 * @param transDate     交易日期(yyyyMMdd)
	 * @return 商户池列表
	 * @throws SQLException
	 */
	public List<MerchPoolBean> listByCondition(String channelCode, String provinceCode, String cityCode, String districtCode,
			String transDate) throws SQLException {
		logger.info("根据条件查询商户池列表，渠道代码[" + channelCode + "]，省份代码[" + provinceCode + "]，城市代码[" + cityCode + "]，地区代码[" + districtCode + "]，交易日期[" + transDate + "]");
		List<MerchPoolBean> list = dao.listByCondition(channelCode, provinceCode, cityCode, districtCode, transDate);
		logger.info("查询到商户池记录数：" + (list != null ? list.size() : 0));
		return list;
	}

	/**
	 * 查询所有启用的商户池记录
	 *
	 * @return 商户池列表
	 * @throws SQLException
	 */
	public List<MerchPoolBean> listAllActive() throws SQLException {
		logger.info("查询所有启用的商户池记录");
		List<MerchPoolBean> list = dao.listAllActive();
		logger.info("查询到启用的商户池记录数：" + (list != null ? list.size() : 0));
		return list;
	}

	/**
	 * 更新命中信息：hit_count加1，last_hit_time更新为当前时间
	 *
	 * @param deviceId 设备ID
	 * @return 更新的行数
	 * @throws SQLException
	 */
	public int updateHitCount(String deviceId) throws SQLException {
		logger.info("更新商户池命中信息，deviceId[" + deviceId + "]");
		// 先根据deviceId查询记录获取ID
		MerchPoolBean bean = dao.getByDeviceId(deviceId);
		if (bean == null) {
			logger.warn("未找到deviceId[" + deviceId + "]对应的商户池记录");
			return 0;
		}
		int result = dao.updateHitCount(bean.getId());
		logger.info("更新商户池命中信息完成，影响行数：" + result);
		return result;
	}

	/**
	 * 更新命中信息：last_hit_time更新为当前时间
	 *
	 * @param deviceId 设备ID
	 * @return 更新的行数
	 * @throws SQLException
	 */
	public int updateLastHitTime(String deviceId) throws SQLException {
		logger.info("更新商户池命中信息，deviceId[" + deviceId + "]");
		// 先根据deviceId查询记录获取ID
		MerchPoolBean bean = dao.getByDeviceId(deviceId);
		if (bean == null) {
			logger.warn("未找到deviceId[" + deviceId + "]对应的商户池记录");
			return 0;
		}
		int result = dao.updateLastHitTime(bean.getId());
		logger.info("更新商户池命中信息完成，影响行数：" + result);
		return result;
	}


	/**
	 * 更新下次允许使用的时间
	 * 业务意图：在商户被选中时设置下次可用时间，实现频率控制
	 *
	 * @param deviceId      设备ID
	 * @param nextAllowTime 下次允许使用的时间
	 * @return 更新的行数
	 * @throws SQLException
	 */
	public int updateNextAllowTime(String deviceId, java.util.Date nextAllowTime) throws SQLException {
		logger.info("更新商户池下次可用时间，deviceId[" + deviceId + "], 下次可用时间[" + nextAllowTime + "]");
		// 先根据deviceId查询记录获取ID
		MerchPoolBean bean = dao.getByDeviceId(deviceId);
		if (bean == null) {
			logger.warn("未找到deviceId[" + deviceId + "]对应的商户池记录");
			return 0;
		}
		int result = dao.updateNextAllowTime(bean.getId(), nextAllowTime);
		logger.info("更新商户池下次可用时间完成，影响行数：" + result);
		return result;
	}

	/**
	 * 更新当日累计金额
	 *
	 * @param deviceId         设备ID
	 * @param transDate   当日日期
	 * @param transAmount 当日累计金额
	 * @return 更新的行数
	 * @throws SQLException
	 */
	public int updateDailyAmount(String deviceId, String transDate, BigDecimal transAmount) throws SQLException {
		logger.info("Update Daily Total Amount，deviceId[" + deviceId + "]，Date[" + transDate + "]，Amount[" + transAmount + "]");
		MerchPoolBean bean = dao.getByDeviceId(deviceId);
		if (bean == null) {
			logger.warn("Can not find deviceId[" + deviceId + "]");
			return 0;
		}
		BigDecimal totalDailyAmount = bean.getTotalDailyAmount();
		if(bean.getTotalDailyDate() == null  || !transDate.equals(bean.getTotalDailyDate())) {
			totalDailyAmount = transAmount;
		}else{
			totalDailyAmount = totalDailyAmount.add(transAmount);
		}
		int result = dao.updateDailyAmount(bean.getId(), transDate, totalDailyAmount);
		logger.info("Updated Daily Total Amount，deviceId");
		return result;
	}

	/**
	 * 更新当月累计金额
	 *
	 * @param deviceId           设备ID
	 * @param transDate   当月日期
	 * @param transAmount 当月累计金额
	 * @return 更新的行数
	 * @throws SQLException
	 */
	public int updateMonthlyAmount(String deviceId, String transDate, BigDecimal transAmount) throws SQLException {
		logger.info("Update Monthly Total Amount，deviceId[" + deviceId + "]，日期[" + transDate + "]，金额[" + transAmount + "]");
		MerchPoolBean bean = dao.getByDeviceId(deviceId);
		if (bean == null) {
			logger.warn("Can not find deviceId[" + deviceId + "]");
			return 0;
		}
		BigDecimal totalMonthlyAmount = bean.getTotalMonthlyAmount();
		String monthPrefix =  transDate.substring(0, 7);
        if(bean.getTotalMonthlyDate() == null  || !monthPrefix.equals(bean.getTotalMonthlyDate())) {
			totalMonthlyAmount = transAmount;
		}else{
			totalMonthlyAmount = totalMonthlyAmount.add(transAmount);
		}
		int result = dao.updateMonthlyAmount(bean.getId(), monthPrefix, totalMonthlyAmount);
		logger.info("Updated Monthly Total Amount，deviceId");
		return result;
	}

	/**
	 * 原子更新当日和当月累计金额（解决竞态条件）
	 *
	 * 使用数据库CASE WHEN实现原子操作，避免"读-改-写"竞态条件。
	 * 业务逻辑：
	 * - 如果日期相同，则累加金额（IFNULL(amount, 0) + transAmount）
	 * - 如果日期不同（跨日/跨月），则重置金额为交易金额
	 *
	 * @param deviceId    设备ID
	 * @param transDate   交易日期(YYYY-MM-DD)
	 * @param transAmount 交易金额
	 * @return 更新的行数
	 * @throws SQLException
	 */
	public int updateDailyAndMonthlyAmount(String deviceId, String transDate, BigDecimal transAmount) throws SQLException {
		logger.info("Update Daily And Monthly Total Amount（原子操作），deviceId[" + deviceId + "], Date[" + transDate + "], Amount[" + transAmount + "]");

		// 提取月份前缀
		String monthPrefix = transDate.length() >= 7 ? transDate.substring(0, 7) : transDate;

		// 直接调用DAO的原子更新方法，无需先读取
		int result = dao.updateDailyAndMonthlyAmount(deviceId, transDate, transAmount, monthPrefix);
		logger.info("Updated Daily And Monthly Total Amount，deviceId[" + deviceId + "], result[" + result + "]");
		return result;
	}

	/**
	 * 新增商户池记录
	 *
	 * @param bean 商户池实体
	 * @return 新增的行数
	 * @throws SQLException
	 */
	public int insert(MerchPoolBean bean) throws SQLException {
		logger.info("新增商户池记录，deviceId[" + bean.getDeviceId() + "]");
		int result = dao.insert(bean);
		logger.info("新增商户池记录完成，影响行数：" + result);
		return result;
	}

	/**
	 * 更新商户池记录
	 *
	 * @param bean 商户池实体
	 * @return 更新的行数
	 * @throws SQLException
	 */
	public int update(MerchPoolBean bean) throws SQLException {
		logger.info("更新商户池记录，ID[" + bean.getId() + "]，deviceId[" + bean.getDeviceId() + "]");
		int result = dao.update(bean);
		logger.info("更新商户池记录完成，影响行数：" + result);
		return result;
	}
}
