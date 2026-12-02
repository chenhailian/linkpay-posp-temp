package com.linkpay.merchpool.dao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;

import com.linkpay.framework.dao.AbstractDao;
import com.linkpay.merchpool.bean.MerchPoolBean;
import com.linkpay.util.DateUtils;

/**
 * 商户池基础信息持久层
 *
 * @project linkpay-posp-merch-pool
 * @author CHAN
 * @date 2026-01-21
 */
public class MerchPoolDao extends AbstractDao<MerchPoolBean> {

	/**
	 * 构造方法
	 */
	public MerchPoolDao(Log logger) {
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
		return (MerchPoolBean) super.get("selectById", id);
	}

	/**
	 * 根据deviceId查询记录
	 *
	 * @param deviceId 设备ID
	 * @return 商户池实体
	 * @throws SQLException
	 */
	public MerchPoolBean getByDeviceId(String deviceId) throws SQLException {
		return (MerchPoolBean) super.get("selectByDeviceId", deviceId);
	}

	/**
	 * 根据条件查询商户池列表
	 * @param channelCode   渠道代码
	 * @param provinceCode  省份代码
	 * @param cityCode      城市代码
	 * @param districtCode  地区代码
	 * @param transDate     交易日期(yyyyMMdd)
	 * @return 商户池列表
	 * @throws SQLException
	 */
	@SuppressWarnings("unchecked")
	public List<MerchPoolBean> listByCondition(String channelCode, String provinceCode, String cityCode, String districtCode,
			String transDate) throws SQLException {
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("channelCode", channelCode);
		param.put("provinceCode", provinceCode);
		param.put("cityCode", cityCode);
		param.put("districtCode", districtCode);
		param.put("transDate", transDate);
		return (List<MerchPoolBean>) super.list("listByCondition", param);
	}

	/**
	 * 查询所有启用的商户池记录
	 *
	 * @return 商户池列表
	 * @throws SQLException
	 */
	@SuppressWarnings("unchecked")
	public List<MerchPoolBean> listAllActive() throws SQLException {
		return (List<MerchPoolBean>) super.list("listActive", null);
	}

	/**
	 * 更新命中信息：hit_count加1，last_hit_time更新为当前时间
	 *
	 * @param id 商户池ID
	 * @return 更新的行数
	 * @throws SQLException
	 */
	public int updateHitCount(Integer id) throws SQLException {
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("id", id);

		return super.update("updateHitCount", param);
	}

	/**
	 * 更新命中信息：last_hit_time更新为当前时间
	 *
	 * @param id 商户池ID
	 * @return 更新的行数
	 * @throws SQLException
	 */
	public int updateLastHitTime(Integer id) throws SQLException {
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("id", id);
		param.put("lastHitTime", new Date());
		return super.update("updateLastHitTime", param);
	}

	/**
	 * 更新下次允许使用的时间
	 * 业务意图：在商户被选中时设置下次可用时间，实现频率控制
	 *
	 * @param id            商户池ID
	 * @param nextAllowTime 下次允许使用的时间
	 * @return 更新的行数
	 * @throws SQLException
	 */
	public int updateNextAllowTime(Integer id, Date nextAllowTime) throws SQLException {
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("id", id);
		param.put("nextAllowTime", nextAllowTime);
		return super.update("updateNextAllowTime", param);
	}

	/**
	 * 更新当日累计金额
	 *
	 * @param id               商户池ID
	 * @param totalDailyDate   当日日期
	 * @param totalDailyAmount 当日累计金额
	 * @return 更新的行数
	 * @throws SQLException
	 */
	public int updateDailyAmount(Integer id, String totalDailyDate, BigDecimal totalDailyAmount) throws SQLException {
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("id", id);
		param.put("totalDailyDate", totalDailyDate);
		param.put("totalDailyAmount", totalDailyAmount);
		return super.update("updateDailyAmount", param);
	}

	/**
	 * 更新当月累计金额
	 *
	 * @param id                 商户池ID
	 * @param totalMonthlyDate   当月日期
	 * @param totalMonthlyAmount 当月累计金额
	 * @return 更新的行数
	 * @throws SQLException
	 */
	public int updateMonthlyAmount(Integer id, String totalMonthlyDate, BigDecimal totalMonthlyAmount) throws SQLException {
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("id", id);
		param.put("totalMonthlyDate", totalMonthlyDate);
		param.put("totalMonthlyAmount", totalMonthlyAmount);
		return super.update("updateMonthlyAmount", param);
	}

	/**
	 * 原子更新当日和当月累计金额（解决竞态条件）
	 * 使用数据库CASE WHEN实现原子操作，无需先读取再写入
	 *
	 * 业务逻辑说明：
	 * - 如果日期相同，则累加金额
	 * - 如果日期不同（跨日/跨月），则重置金额为交易金额
	 *
	 * @param deviceId         设备ID
	 * @param totalDailyDate   当日日期(YYYY-MM-DD)
	 * @param transAmount      交易金额
	 * @param totalMonthlyDate 当月日期(YYYY-MM)
	 * @return 更新的行数
	 * @throws SQLException
	 */
	public int updateDailyAndMonthlyAmount(String deviceId, String totalDailyDate, BigDecimal transAmount,
										   String totalMonthlyDate) throws SQLException {
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("deviceId", deviceId);
		param.put("totalDailyDate", totalDailyDate);
		param.put("transAmount", transAmount);
		param.put("totalMonthlyDate", totalMonthlyDate);
		return super.update("updateDailyAndMonthlyAmount", param);
	}

	public int updateTransTime(Integer id, String transDateTime) throws SQLException {
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("id", id);
		param.put("transDateTime", transDateTime);
		return super.update("updateTransTime", param);
	}


	/**
	 * 新增商户池记录
	 *
	 * @param bean 商户池实体
	 * @return 新增的行数
	 * @throws SQLException
	 */
	public int insert(MerchPoolBean bean) throws SQLException {
		return super.insert("insert", bean);
	}

	/**
	 * 更新商户池记录
	 *
	 * @param bean 商户池实体
	 * @return 更新的行数
	 * @throws SQLException
	 */
	public int update(MerchPoolBean bean) throws SQLException {
		return super.update("update", bean);
	}
}
