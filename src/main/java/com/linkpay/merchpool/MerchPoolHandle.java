package com.linkpay.merchpool;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.*;
import java.util.stream.Collectors;

import com.linkpay.bank.bean.BankMerchBean;
import com.linkpay.framework.util.Config;
import com.linkpay.framework.util.PrintUtils;
import org.apache.commons.logging.Log;
import org.jpos.transaction.Context;

import com.linkpay.bank.bean.BankTransBean;
import com.linkpay.bank.service.BankTransService;
import com.linkpay.framework.util.I18nUtil;
import com.linkpay.merchpool.bean.MerchMccParamsBean;
import com.linkpay.merchpool.bean.MerchPoolBean;
import com.linkpay.merchpool.frequency.MerchFrequencyManager;
import com.linkpay.merchpool.frequency.MerchFrequencyManagerFactory;
import com.linkpay.merchpool.service.MerchMccParamsService;
import com.linkpay.merchpool.service.MerchPoolService;
import com.linkpay.util.ContextUtil;
import com.linkpay.util.DateUtils;

/**
 * 商户池匹配处理类
 * 负责从商户池中匹配合适的商户
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2026-01-22
 */
public class MerchPoolHandle {

	/**
	 * 日志对象
	 */
	private Log logger;

	/**
	 * 配置对象
	 */
	private org.jpos.core.Configuration cfg;

	/**
	 * 交易信息的业务处理层
	 */
	private BankTransService transService;

	/**
	 * 商户池业务处理层
	 */
	private MerchPoolService merchPoolService;

	/**
	 * MCC参数业务处理层
	 */
	private MerchMccParamsService merchMccParamsService;

	/**
	 * 商户池频率控制管理器
	 */
	private MerchFrequencyManager frequencyManager;

	/**
	 * 构造方法
	 *
	 * @param logger 日志对象
	 * @param cfg    配置对象
	 */
	public MerchPoolHandle(Log logger, org.jpos.core.Configuration cfg) {
		this.logger = logger;
		this.cfg = cfg;
		this.transService = new BankTransService(logger);
		this.merchPoolService = new MerchPoolService(logger);
		this.frequencyManager = MerchFrequencyManagerFactory.getInstance();
		this.merchMccParamsService = new MerchMccParamsService(logger);
	}

	/**
	 * 从商户池中获取匹配的商户
	 *
	 * @param context      交易上下文
	 * @param trans        交易信息
	 * @param provinceCode 省份代码
	 * @param cityCode     城市代码
	 * @param districtCode 区代码
	 * @return 命中的MerchPoolBean，如果没有命中返回null
	 */
	public MerchPoolBean getMerchFromPool(Context context,
										  BankMerchBean merch,
										  BankTransBean trans,
										  String provinceCode,
										  String cityCode,
										  String districtCode) {
		try {
			MerchPoolBean selectedMerch = null;
			logger.info("========== 开始商户池匹配 ==========");
			logger.info("渠道名称" + merch.getChannelName() + ", "
					+ "交易信息: 卡号=" + trans.getCardno() + ", "
					+ "金额=" + trans.getAmount()
					+ ", 日期=" + trans.getTransDate()
					+ ", 时间=" + trans.getTransTime());
			logger.info("地址信息: 省份=" + provinceCode + ", 城市=" + cityCode + ", 区=" + districtCode);
			PrintUtils.setEnablePrintTable(false);
			ContextUtil.putRespInfo(context, "ZZ", I18nUtil.getMessage("merch.pool.system.busy.try.later"));

			// 构建交易日期时间字符串
			// 交易日期格式: YYYY-MM-DD, 交易时间格式: HH:MM:SS
			String transDate = trans.getTransDate();
			String transTime = trans.getTransTime();
			BigDecimal txnAmount = trans.getAmount();
			String cardno = trans.getCardno();
			// 提取年月前缀 (从 YYYY-MM-DD 中提取 YYYY-MM)
			String monthPrefix = transDate.length() >= 7 ? transDate.substring(0, 7) : transDate;

			String channelCode = merch.getChannelCode();
			// 4.1 获取基础商户列表（满足地址、有效期、状态条件）
			logger.info("4.1 获取基础商户列表（满足地址、有效期、状态条件）");
			List<MerchPoolBean> merchPoolList = getBaseMerchList(context, channelCode, provinceCode, cityCode,
					districtCode, transDate);
			if (merchPoolList == null || merchPoolList.isEmpty()) {
				logger.warn("商户池基础筛选后无有效商户");
				ContextUtil.putRespInfo(context, "ZZ", I18nUtil.getMessage("merch.pool.system.busy.try.later"));
				return null;
			}
			logger.info("获取基础商户列表（满足地址、有效期、状态条件）商户池数量及列表: " + merchPoolList.size());
			PrintUtils.printAsTable(merchPoolList, "deviceId", "mccCode", "addrCityCode", "addrDistrictCode", "totalDailyDate", "totalDailyAmount", "totalMonthlyDate", "totalMonthlyAmount", "mccName");


			// 4.2 获取商户池中所有不同的MCC码
			logger.info("4.2 开始获取商户池中所有不同的MCC码");
			Set<String> merchPoolMccCodeSet = merchPoolList.stream()
					.map(MerchPoolBean::getMccCode)
					.collect(Collectors.toSet());
			logger.info("获取商户池中所有不同的MCC码数量: " + merchPoolMccCodeSet.size());
			logger.info("获取商户池中所有不同的MCC码列表: " + merchPoolMccCodeSet);

			// 4.2.2 读取MCC参数配置
			logger.info("4.2.2 开始读取MCC参数配置");
			List<MerchMccParamsBean> merchMccParamsList = merchMccParamsService.listByChannelCode(channelCode);
			if (merchMccParamsList == null || merchMccParamsList.isEmpty()) {
				logger.warn("MCC参数配置为空，跳过MCC相关过滤");
				return filterAndSelectMerchant(context, merchPoolList, null, cardno, transDate, monthPrefix);

			}
			logger.info("MCC码参数数量和列表: " + merchMccParamsList.size());
			PrintUtils.printAsTable(merchMccParamsList, "mccCode", "chkTxnValidTime", "txnValidStartTime", "txnValidEndTime", "chkTxnMinIntervalMin", "txnMinIntervalMin",  "mccName");

			// 4.2.3 获取商户池和MCC参数共同支持的MCC码
			logger.info("4.2.3 开始获取商户池和MCC参数共同支持的MCC码");
			List<MerchMccParamsBean> supportMccParamsList = merchMccParamsList.stream()
					.filter(mcc -> merchPoolMccCodeSet.contains(mcc.getMccCode()))
					.collect(Collectors.toList());
			logger.info("共同支持的MCC参数及列表: " + supportMccParamsList.size());
			PrintUtils.printAsTable(supportMccParamsList, "mccCode", "chkTxnValidTime", "txnValidStartTime", "txnValidEndTime", "chkTxnAmtLimit", "txnAmtLimit",  "mccName");
			if (supportMccParamsList.isEmpty()) {
				logger.warn("4.2.3 无共同支持的MCC码，使用商户池全部商户");
				return filterAndSelectMerchant(context, merchPoolList, merchMccParamsList, cardno, transDate, monthPrefix);
			}


			// 4.3 检查单笔交易限额
			logger.info("4.3 开始检查单笔交易限额，交易金额：" + txnAmount);
			supportMccParamsList = filterByTxnAmtLimit(context, supportMccParamsList, txnAmount);
			if (supportMccParamsList == null || supportMccParamsList.isEmpty()) {
				return null; // 错误信息已在filterByTxnAmtLimit中设置
			}
			logger.info("单笔交易限额检查后剩余MCC数量及列表：" + supportMccParamsList.size());
			PrintUtils.printAsTable(supportMccParamsList,"mccCode", "chkTxnValidTime", "txnValidStartTime", "txnValidEndTime", "chkTxnAmtLimit", "txnAmtLimit",  "mccName");

			// 4.4 检查交易有效时间
			logger.info("4.4 开始检查交易有效时间，交易时间：" + transTime);
			supportMccParamsList = filterByTxnValidTime(context, supportMccParamsList, transTime);
			if (supportMccParamsList == null || supportMccParamsList.isEmpty()) {
				return null; // 错误信息已在filterByTxnValidTime中设置
			}
			logger.info("交易有效时间检查后剩余MCC数量和列表：" + supportMccParamsList.size());
			PrintUtils.printAsTable(supportMccParamsList,"mccCode", "chkTxnValidTime", "txnValidStartTime", "txnValidEndTime", "chkTxnMinIntervalMin", "txnMinIntervalMin",  "mccName");

			// 4.5 获取该卡号当日所有不同商户的最后交易记录
			logger.info("4.5 获取该卡号当日所有不同商户的最后交易记录");
			List<BankTransBean> lastTransDateTimeList = transService.listLastTransByCardToday(cardno, transDate);
			logger.info("该卡号当日已交易的商户记录数和列表: " + (lastTransDateTimeList != null ? lastTransDateTimeList.size() : 0));
			PrintUtils.printAsTable(lastTransDateTimeList, "deviceId", "mccCode", "cardno", "transDate", "transTime", "amount");

			// 4.6 检查交易最小间隔时间
			logger.info("4.6 开始检查交易最小间隔时间");
			merchPoolList = filterByTxnMinInterval(context, merchPoolList, supportMccParamsList,
					lastTransDateTimeList, transDate, transTime);
			if (merchPoolList == null || merchPoolList.isEmpty()) {
				ContextUtil.putRespInfo(context, "ZZ", I18nUtil.getMessage("merch.pool.txn.freq.too.high"));
				logger.info("所有MCC交易间隔时间检查均不通过");
				return null;
			}
			logger.info("交易最小间隔时间检查后剩余MCC数量及列表：" + supportMccParamsList.size());
			PrintUtils.printAsTable(supportMccParamsList,"mccCode", "chkDailyAmtLimit", "dailyAmtLimit", "chkMonthlyAmtLimit", "monthlyAmtLimit", "chkTxnMinIntervalMin", "txnMinIntervalMin",  "mccName");

			// 4.7 检查单日/单月累计限额，并更新merchPoolList
			logger.info("4.7 检查单日/单月累计限额");
			merchPoolList = filterByAmtLimit(context, merchPoolList, supportMccParamsList,
					txnAmount, transDate, monthPrefix);
			if (merchPoolList == null || merchPoolList.isEmpty()) {
				logger.info("检查单日/单月累计限额过滤后无有效商户");
				ContextUtil.putRespInfo(context, "ZZ", I18nUtil.getMessage("merch.pool.system.busy.try.later"));
				return null;
			}
			logger.info("检查单日/单月累计限额过滤后商户池数量及列表: " + merchPoolList.size());
			PrintUtils.printAsTable(merchPoolList, "deviceId", "mccCode", "addrCityCode", "addrDistrictCode", "totalDailyDate", "totalDailyAmount", "totalMonthlyDate", "totalMonthlyAmount", "mccName");

			// 根据过滤后的MCC参数，保留相同mcccode的商户记录
			logger.info("4.8 根据过滤后的MCC参数，保留相同mcccode的商户记录");
			Set<String> validMccCodes = supportMccParamsList.stream()
					.map(MerchMccParamsBean::getMccCode)
					.collect(Collectors.toSet());
			merchPoolList = merchPoolList.stream()
					.filter(mp -> validMccCodes.contains(mp.getMccCode()))
					.collect(Collectors.toList());
			logger.info("MCC码过滤后商户池数量及列表: " + merchPoolList.size());
			PrintUtils.printAsTable(merchPoolList, "deviceId", "mccCode", "addrCityCode", "addrDistrictCode", "totalDailyDate", "totalDailyAmount", "totalMonthlyDate", "totalMonthlyAmount", "mccName");

			if (merchPoolList.isEmpty()) {
				logger.info("MCC码过滤后无有效商户");
				ContextUtil.putRespInfo(context, "ZZ", I18nUtil.getMessage("merch.pool.system.busy.try.later"));
				return null;
			}

			// 4.9 风险控制：优先选择未使用过的商户
			return filterAndSelectMerchant(context, merchPoolList, supportMccParamsList, cardno, transDate, monthPrefix);

		} catch (Exception e) {
			logger.error("商户池匹配异常", e);
			ContextUtil.putRespInfo(context, "ZZ", I18nUtil.getMessage("merch.pool.system.busy.try.later"));
			return null;
		}
	}

	/**
	 * 更新商户池命中信息
	 *
	 * @param deviceId 设备ID
	 */
	public void updateHitCount(String deviceId) {
		try {
			merchPoolService.updateHitCount(deviceId);
		} catch (Exception e) {
			logger.warn("更新商户池命中和开始时间信息失败", e);
		}
	}

	/**
	 * 4.1 获取基础商户列表（满足地址、有效期、状态条件）
	 */
	private List<MerchPoolBean> getBaseMerchList(Context context, String channelCode, String provinceCode, String cityCode,
			String districtCode, String transDate) throws SQLException {
		logger.info("执行基础商户列表查询，条件：渠道=" + channelCode + ", 省份=" + provinceCode + ", 城市=" + cityCode +
				", 区=" + districtCode + ", 交易日期=" + transDate);
		return merchPoolService.listByCondition(channelCode, provinceCode, cityCode, districtCode, transDate);
	}

	/**
	 * 4.3 检查单笔交易限额
	 */
	private List<MerchMccParamsBean> filterByTxnAmtLimit(Context context,
			List<MerchMccParamsBean> mccParamsList, BigDecimal txnAmount) {

		// 使用 stream 过滤，保留不需检查或检查通过的 MCC
		List<MerchMccParamsBean> result = mccParamsList.stream()
				.filter(mccParam -> {
					// 如果不需要检查交易限额，直接保留
					if (mccParam.getChkTxnAmtLimit() != 1) {
						return true;
					}

					// 检查单笔交易限额（交易金额不能超过限额）
					if (mccParam.getTxnAmtLimit() != null && txnAmount.compareTo(mccParam.getTxnAmtLimit()) > 0) {
						logger.info("MCC[" + mccParam.getMccCode() + "]交易限额检查不通过，交易金额：" + txnAmount + "，限额：" + mccParam.getTxnAmtLimit());
						return false;
					}

					return true;
				})
				.collect(Collectors.toList());

		if (result.isEmpty()) {
			// 只在失败时才计算最大限额，避免无意义的计算
			BigDecimal maxAmtFailed = mccParamsList.stream()
					.filter(mcc -> mcc.getChkTxnAmtLimit() == 1 && mcc.getTxnAmtLimit() != null)
					.map(MerchMccParamsBean::getTxnAmtLimit)
					.max(BigDecimal::compareTo)
					.orElse(null);

			if (maxAmtFailed != null) {
				ContextUtil.putRespInfo(context, "ZZ", I18nUtil.getMessage("merch.pool.txn.amt.above.max", maxAmtFailed));
			}
			logger.info("所有MCC交易限额检查均不通过");
			return null;
		}
		return result;
	}

	/**
	 * 4.4 检查交易有效时间
	 */
	private List<MerchMccParamsBean> filterByTxnValidTime(Context context,
			List<MerchMccParamsBean> mccParamsList, String transTime) {


		// 使用 stream 过滤，保留不需检查或检查通过的 MCC
		List<MerchMccParamsBean> result = mccParamsList.stream()
				.filter(mccParam -> {
					// 如果不需要检查交易有效时间，直接保留
					if (mccParam.getChkTxnValidTime() != 1) {
						return true;
					}

					String startTime = mccParam.getTxnValidStartTime();
					String endTime = mccParam.getTxnValidEndTime();

					// 检查当前交易时间是否在有效时间段内
					if (isTimeInRange(transTime, startTime, endTime)) {
						return true;
					} else {
						logger.info("MCC[" + mccParam.getMccCode() + "]交易时间检查不通过，有效时间段：" + startTime + " ~ " + endTime);
						return false;
					}
				})
				.collect(Collectors.toList());

		if (result.isEmpty()) {
			// 只在失败时才计算时间范围，避免无意义的计算
			String minStartTime = mccParamsList.stream()
					.filter(mcc -> mcc.getChkTxnValidTime() == 1 && mcc.getTxnValidStartTime() != null)
					.map(MerchMccParamsBean::getTxnValidStartTime)
					.min(String::compareTo)
					.orElse(null);

			String maxEndTime = mccParamsList.stream()
					.filter(mcc -> mcc.getChkTxnValidTime() == 1 && mcc.getTxnValidEndTime() != null)
					.map(MerchMccParamsBean::getTxnValidEndTime)
					.max(String::compareTo)
					.orElse(null);

			String startTimeDisplay = formatTimeForDisplay(minStartTime);
			String endTimeDisplay = formatTimeForDisplay(maxEndTime);
			ContextUtil.putRespInfo(context, "ZZ", I18nUtil.getMessage("merch.pool.txn.time.invalid", startTimeDisplay, endTimeDisplay));
			logger.info("所有MCC交易时间检查均不通过");
			return null;
		}
		return result;
	}

	/**
	 * 判断时间是否在指定范围内
	 * 交易时间格式: HH:MM:SS (如 09:30:15)
	 * 数据库时间格式: HH:MM (如 09:30)
	 * 比较时统一转为 HHmm 格式
	 * 支持跨午夜的时间范围（如 22:00 ~ 02:00）
	 */
	private boolean isTimeInRange(String time, String startTime, String endTime) {
		if (time == null || time.isEmpty()) {
			return true;
		}
		// 将交易时间(HH:MM:SS)转为HHmm格式
		String normalizedTime = normalizeTransTime(time);
		// 将数据库时间(HH:MM)转为HHmm格式
		String normalizedStart = normalizeDbTime(startTime);
		String normalizedEnd = normalizeDbTime(endTime);

		if (normalizedStart == null || normalizedEnd == null) {
			return true;
		}

		logger.info("时间比较: 交易时间=" + normalizedTime + ", 开始时间=" + normalizedStart + ", 结束时间=" + normalizedEnd);

		// 判断是否为跨午夜场景：开始时间 > 结束时间（如 22:00 ~ 02:00）
		if (normalizedStart.compareTo(normalizedEnd) > 0) {
			// 跨午夜场景：时间在开始时间之后 OR 时间在结束时间之前
			// 例如：22:00 ~ 02:00，则 23:30 在范围内（>=22:00），01:30 也在范围内（<=02:00）
			return normalizedTime.compareTo(normalizedStart) >= 0 || normalizedTime.compareTo(normalizedEnd) <= 0;
		} else {
			// 正常场景：开始时间 <= 时间 <= 结束时间
			return normalizedTime.compareTo(normalizedStart) >= 0 && normalizedTime.compareTo(normalizedEnd) <= 0;
		}
	}

	/**
	 * 标准化交易时间格式
	 * 输入: HH:MM:SS (如 09:30:15)
	 * 输出: HHmm (如 0930)
	 */
	private String normalizeTransTime(String time) {
		if (time == null || time.isEmpty()) {
			return null;
		}
		// 移除冒号后取前4位，忽略秒
		String noColon = time.replace(":", "");
		if (noColon.length() >= 4) {
			return noColon.substring(0, 4);
		}
		return noColon;
	}

	/**
	 * 标准化数据库时间格式
	 * 输入: HH:MM (如 09:30)
	 * 输出: HHmm (如 0930)
	 */
	private String normalizeDbTime(String time) {
		if (time == null || time.isEmpty()) {
			return null;
		}
		// 移除冒号
		return time.replace(":", "");
	}

	/**
	 * 格式化时间用于显示
	 * 输出格式: HH:MM
	 */
	private String formatTimeForDisplay(String time) {
		if (time == null || time.isEmpty()) {
			return "";
		}
		// 如果已经是HH:MM格式，直接返回
		if (time.contains(":")) {
			return time;
		}
		// 否则转换为HH:MM格式
		if (time.length() >= 4) {
			return time.substring(0, 2) + ":" + time.substring(2, 4);
		}
		return time;
	}

	/**
	 * 4.6 开始检查交易最小间隔时间
	 */
	private List<MerchPoolBean> filterByTxnMinInterval(Context context,
															List<MerchPoolBean> merchPoolList,
															List<MerchMccParamsBean> mccParamsList,
															List<BankTransBean> lastTransList,
															String transDate, String transTime) {



		if (lastTransList == null || lastTransList.isEmpty()) {
			logger.info("无历史交易记录，跳过间隔时间检查");
			return merchPoolList;
		}

		// 将 mccParamsList 转换为 Map，以 mccCode 为 key，优化查找性能
		// 使用合并函数处理重复键：保留第一条记录，忽略后续重复记录
		Map<String, MerchMccParamsBean> mccParamsMap = mccParamsList.stream()
				.collect(Collectors.toMap(MerchMccParamsBean::getMccCode, param -> param, (existing, replacement) -> existing));

		// 过滤出 lastTransList 中 mccCode 相同且需要检查间隔的记录
		List<BankTransBean> sameMccTransList = lastTransList.stream()
				.filter(trans -> {
					MerchMccParamsBean param = mccParamsMap.get(trans.getMccCode());
					// 只保留需要检查间隔时间的 MCC
					return param != null
							&& param.getChkTxnMinIntervalMin() == 1
							&& param.getTxnMinIntervalMin() != null;
				})
				.collect(Collectors.toList());

		logger.info("从该卡当日不同商户交易记录中过滤出需检查间隔的记录：" + sameMccTransList.size());
		PrintUtils.printAsTable(sameMccTransList, "deviceId", "mccCode", "cardno", "transDate", "transTime", "amount");

		if (sameMccTransList.isEmpty()) {
			logger.info("无需检查间隔的交易记录");
			return merchPoolList;
		}

		// 收集需要过滤掉的 deviceId
		Set<String> deviceIdsToRemove = new HashSet<>();

		// 遍历相同MCC的历史交易记录，检查时间间隔
		for (BankTransBean lastTrans : sameMccTransList) {
			try {
				String mccCode = lastTrans.getMccCode();
				String deviceId = lastTrans.getDeviceId();
				MerchMccParamsBean mccParam = mccParamsMap.get(mccCode);

				// 日期格式: YYYY-MM-DD, 时间格式: HH:MM:SS
				// 拼接为: YYYY-MM-DD HH:MM:SS
				String lastTransDateTime = DateUtils.contactDateTime(lastTrans.getTransDate(), lastTrans.getTransTime());
				String currentTransDateTime = DateUtils.contactDateTime(transDate, transTime);
				int minIntervalMin = mccParam.getTxnMinIntervalMin();

				// 计算时间差（分钟）
				long minutesDiff = calculateMinutesDiff(lastTransDateTime, currentTransDateTime);

				logger.info("deviceId[" + deviceId + "] "+ "MCC[" + mccCode + "]上次交易时间: " + lastTransDateTime +
						", 当前交易时间: " + currentTransDateTime +
						", 间隔: " + minutesDiff + "分钟, 要求: " + minIntervalMin + "分钟");

				if (minutesDiff < minIntervalMin) {
					logger.info("MCC[" + mccCode + "]交易间隔时间检查不通过，间隔：" + minutesDiff + "分钟，要求：" + minIntervalMin + "分钟");
					deviceIdsToRemove.add(deviceId);
				} else {
					logger.info("MCC[" + mccCode + "]交易间隔时间检查通过，间隔：" + minutesDiff + "分钟，要求：" + minIntervalMin + "分钟");
				}
			} catch (Exception e) {
				logger.warn("计算交易时间间隔失败", e);
			}
		}

		// 如果有需要过滤的商户，统一过滤并打印结果
		if (!deviceIdsToRemove.isEmpty()) {
			logger.info("原来merchPoolList列表记录：" + merchPoolList.size());
			PrintUtils.printAsTable(merchPoolList, "deviceId", "mccCode", "addrCityCode", "addrDistrictCode", "totalDailyDate", "totalDailyAmount", "totalMonthlyDate", "totalMonthlyAmount", "mccName");

			List<MerchPoolBean> filteredList = merchPoolList.stream()
					.filter(merch -> !deviceIdsToRemove.contains(merch.getDeviceId()))
					.collect(Collectors.toList());

			logger.info("从 merchPoolList 中过滤掉 " + deviceIdsToRemove.size() + " 个 deviceId: " + deviceIdsToRemove);
			logger.info("过滤后剩余商户数量：" + filteredList.size());
			PrintUtils.printAsTable(filteredList, "deviceId", "mccCode", "addrCityCode", "addrDistrictCode", "totalDailyDate", "totalDailyAmount", "totalMonthlyDate", "totalMonthlyAmount", "mccName");

			return filteredList;
		}

		return merchPoolList;
	}

	/**
	 * 计算两个日期时间之间的分钟差
	 * 日期时间格式: YYYY-MM-DD HH:MM:SS
	 */
	private long calculateMinutesDiff(String dateTime1, String dateTime2) throws ParseException {
		java.util.Date date1 = DateUtils.stringToDateTime(DateUtils.YMDHMS_S, dateTime1);
		java.util.Date date2 = DateUtils.stringToDateTime(DateUtils.YMDHMS_S, dateTime2);
		return DateUtils.dateDiff(date1, date2, "m");
	}

	/**
	 * 4.7 检查单日/单月累计限额
	 */
	private List<MerchPoolBean> filterByAmtLimit(Context context, final List<MerchPoolBean> merchPoolList,
			List<MerchMccParamsBean> mccParamsList, BigDecimal txnAmount, String transDate, String monthPrefix) {

		// 将 mccParamsList 转换为 Map，优化查找性能
		// 使用合并函数处理重复键：保留第一条记录，忽略后续重复记录
		Map<String, MerchMccParamsBean> mccParamsMap = mccParamsList.stream()
				.collect(Collectors.toMap(MerchMccParamsBean::getMccCode, param -> param, (existing, replacement) -> existing));

		// 使用 stream filter 过滤，避免在循环中修改集合
		List<MerchPoolBean> result = merchPoolList.stream()
				.filter(merchPool -> {
					String mccCode = merchPool.getMccCode();
					MerchMccParamsBean mccParam = mccParamsMap.get(mccCode);

					// 如果没有对应的 MCC 参数，保留该商户
					if (mccParam == null) {
						return true;
					}

					// 检查当日累计限额
					if (mccParam.getChkDailyAmtLimit() == 1 && mccParam.getDailyAmtLimit() != null) {
						BigDecimal dailyTotalAmt = merchPool.getTotalDailyAmount();
						if (dailyTotalAmt == null) {
							dailyTotalAmt = BigDecimal.ZERO;
						}
						// 如果日期不是当天，累计金额应重置为0
						if (!transDate.equals(merchPool.getTotalDailyDate())) {
							dailyTotalAmt = BigDecimal.ZERO;
						}
						BigDecimal newDailyTotal = dailyTotalAmt.add(txnAmount);
						if (newDailyTotal.compareTo(mccParam.getDailyAmtLimit()) > 0) {
							logger.info("商户[" + merchPool.getDeviceId() + "] 当日累计限额超限，当日累计: " +
									dailyTotalAmt + ", 本次交易金额: " + txnAmount + ",要求的限额: " + mccParam.getDailyAmtLimit());
							return false; // 过滤掉该商户
						}
						logger.info("商户[" + merchPool.getDeviceId() + "] 当日累计限额通过，当日累计: " +
								dailyTotalAmt + ", 本次交易金额: " + txnAmount + ",要求的限额: " + mccParam.getDailyAmtLimit());
					}else{
						logger.info("商户[" + merchPool.getDeviceId() + "]" + "MCC[" + mccCode + "]当日累计限额不检查");
					}

					// 检查当月累计限额
					if (mccParam.getChkMonthlyAmtLimit() == 1 && mccParam.getMonthlyAmtLimit() != null) {
						BigDecimal monthlyTotalAmt = merchPool.getTotalMonthlyAmount();
						if (monthlyTotalAmt == null) {
							monthlyTotalAmt = BigDecimal.ZERO;
						}
						// 如果月份不是当月，累计金额应重置为0
						if (!monthPrefix.equals(merchPool.getTotalMonthlyDate())) {
							monthlyTotalAmt = BigDecimal.ZERO;
						}
						BigDecimal newMonthlyTotal = monthlyTotalAmt.add(txnAmount);
						if (newMonthlyTotal.compareTo(mccParam.getMonthlyAmtLimit()) > 0) {
							logger.info("商户[" + merchPool.getDeviceId() + "]当月累计限额超限，当月累计：" +
									monthlyTotalAmt + "，本次交易：" + txnAmount + "，限额：" + mccParam.getMonthlyAmtLimit());
							return false; // 过滤掉该商户
						}
						logger.info("商户[" + merchPool.getDeviceId() + "]当月累计限额通过，当月累计：" +
								monthlyTotalAmt + "，本次交易：" + txnAmount + "，限额：" + mccParam.getMonthlyAmtLimit());
					}else{
						logger.info("商户[" + merchPool.getDeviceId() + "]" + "MCC[" + mccCode + "]当月累计限额不检查");
					}

					return true; // 保留该商户
				})
				.collect(Collectors.toList());

		return result;
	}

	/**
	 * 4.7 风险控制过滤并选择商户
	 * @return 满足条件的MerchPoolBean，如果没有匹配返回null
	 */
private MerchPoolBean filterAndSelectMerchant(Context context, List<MerchPoolBean> merchPoolList,
			List<MerchMccParamsBean> mccParamsList, String cardno, String transDate, String monthPrefix) throws SQLException {
	    logger.info("4.9 风险控制：优先选择未使用过的商户");
		logger.info("开始风险控制过滤，当前商户池数量：" + merchPoolList.size());

		// 获取该卡号当日已使用的所有商户，转为 Set 优化查找性能
		List<String> usedDeviceIdsList = transService.listUsedDeviceIdsByCardToday(cardno, transDate);
		Set<String> usedDeviceIds = usedDeviceIdsList != null ? new HashSet<>(usedDeviceIdsList) : new HashSet<>();
		logger.info("该卡号单日已使用的商户数量：" + usedDeviceIds.size());
		logger.info("该卡号单日已使用的商户列表: " + usedDeviceIds);

		// 4.9.1 该卡号单日未使用过的商户
		logger.info("4.9.1 该卡号单日未使用过的商户");
		List<MerchPoolBean> unusedMerchPoolList = merchPoolList.stream()
				.filter(mp -> !usedDeviceIds.contains(mp.getDeviceId()))
				.collect(Collectors.toList());

		logger.info("该卡号单日未使用过的商户数量：" + unusedMerchPoolList.size());
		PrintUtils.printAsTable(unusedMerchPoolList, "deviceId", "mccCode", "addrCityCode", "addrDistrictCode", "totalDailyDate", "totalDailyAmount", "totalMonthlyDate", "totalMonthlyAmount", "mccName");

		// 如果存在未使用过的商户，直接从中随机选择
		if (!unusedMerchPoolList.isEmpty()) {
			logger.info("4.9.1.1 该卡号单日存在未使用过的商户，直接从中随机选择");
			return filterAndSelectMerchantByFrequency(context, unusedMerchPoolList, mccParamsList);
		}

		// 4.9.1.2 该卡号单日无未使用过的商户，开始检查交易次数限制
		logger.info("4.9.1.2 该卡号单日无未使用过的商户，开始检查交易次数限制");

		int dailyMaxHit = Config.getDailyTxnMaxHitPerCard();
		int monthlyMaxHit = Config.getMonthlyTxnMaxHitPerCard();

		// 批量查询所有商户的交易次数，避免 N+1 查询问题
		Set<String> deviceIdSet = merchPoolList.stream()
				.map(MerchPoolBean::getDeviceId)
				.collect(Collectors.toSet());

		Map<String, Integer> dailyCountMap = transService.countDailyTxnByCardAndDevices(cardno, deviceIdSet, transDate);
		Map<String, Integer> monthlyCountMap = transService.countMonthlyTxnByCardAndDevices(cardno, deviceIdSet, monthPrefix);

		// 使用 stream 过滤，避免手动管理集合
		List<MerchPoolBean> filteredList = merchPoolList.stream()
				.filter(merchPool -> {
					String deviceId = merchPool.getDeviceId();

					// 4.6.2.1 检查当日交易次数
					Integer dailyCount = dailyCountMap.get(deviceId);
					boolean dailyExceeded = dailyCount != null && dailyCount >= dailyMaxHit;
					if (dailyExceeded) {
						logger.info("商户[" + deviceId + "]单日交易次数已达上限：" + dailyCount + "/" + dailyMaxHit);
					}

					// 4.6.2.2 检查当月交易次数
					Integer monthlyCount = monthlyCountMap.get(deviceId);
					boolean monthlyExceeded = monthlyCount != null && monthlyCount >= monthlyMaxHit;
					if (monthlyExceeded) {
						logger.info("商户[" + deviceId + "]单月交易次数已达上限：" + monthlyCount + "/" + monthlyMaxHit);
					}

					// 过滤逻辑：只要有一个超限就过滤掉
					return !dailyExceeded && !monthlyExceeded;
				})
				.collect(Collectors.toList());

		// 如果所有商户都被过滤，分析超限原因
		if (filteredList.isEmpty()) {
			// 使用 stream 检查是否所有商户都当日超限
			boolean allDailyExceeded = merchPoolList.stream()
					.allMatch(merchPool -> {
						Integer dailyCount = dailyCountMap.get(merchPool.getDeviceId());
						return dailyCount != null && dailyCount >= dailyMaxHit;
					});

			// 使用 stream 检查是否所有商户都当月超限
			boolean allMonthlyExceeded = merchPoolList.stream()
					.allMatch(merchPool -> {
						Integer monthlyCount = monthlyCountMap.get(merchPool.getDeviceId());
						return monthlyCount != null && monthlyCount >= monthlyMaxHit;
					});

			// 根据超限情况设置错误提示
			if (allDailyExceeded && allMonthlyExceeded) {
				ContextUtil.putRespInfo(context, "ZZ", I18nUtil.getMessage("merch.pool.daily.and.monthly.txn.limit.exceeded", dailyMaxHit, monthlyMaxHit));
			} else if (allDailyExceeded) {
				ContextUtil.putRespInfo(context, "ZZ", I18nUtil.getMessage("merch.pool.daily.txn.limit.exceeded", dailyMaxHit));
			} else if (allMonthlyExceeded) {
				ContextUtil.putRespInfo(context, "ZZ", I18nUtil.getMessage("merch.pool.monthly.txn.limit.exceeded", monthlyMaxHit));
			} else {
				// 其他情况（理论上不应该出现）
				ContextUtil.putRespInfo(context, "ZZ", I18nUtil.getMessage("merch.pool.system.busy.try.later"));
			}
			return null;
		}

		logger.info("4.9 当前卡单日/月交易次数限制过滤后剩余商户数量：" + filteredList.size());
		PrintUtils.printAsTable(filteredList, "deviceId", "mccCode", "addrCityCode", "addrDistrictCode", "totalDailyDate", "totalDailyAmount", "totalMonthlyDate", "totalMonthlyAmount", "mccName");

		// 4.10 过滤使用频率过高的商户
		return filterAndSelectMerchantByFrequency(context, filteredList, mccParamsList);
	}


	/**
	 * 4.11 从商户列表中随机选择一个商户
	 * @return 随机选中的MerchPoolBean
	 */
	private MerchPoolBean selectMerchantByRandom(List<MerchPoolBean> merchPoolList) {
		if (merchPoolList == null || merchPoolList.isEmpty()) {
			return null;
		}
		logger.info("4.11 从商户列表中随机选择一个商户");
		Random random = new Random();
		int index = random.nextInt(merchPoolList.size());
		MerchPoolBean selected = merchPoolList.get(index);

		logger.info("随机选中商户，deviceId：" + selected.getDeviceId() +
				"，MCC名称：" + selected.getMccName() +
				"，MCC码：" + selected.getMccCode());
		PrintUtils.printAsKeyValue(selected, "deviceId", "mccCode", "addrCityCode", "addrDistrictCode", "totalDailyDate", "totalDailyAmount", "totalMonthlyDate", "totalMonthlyAmount", "mccName");

		return selected;
	}


	/**
	 * 4.10 商户使用频率控制过滤并选择商户
	 *
	 * @param merchPoolList 候选商户列表
	 * @param mccParamsList MCC参数列表
	 * @return 随机选中的MerchPoolBean
	 */
	private MerchPoolBean filterAndSelectMerchantByFrequency(Context context, List<MerchPoolBean> merchPoolList,
	                                           List<MerchMccParamsBean> mccParamsList) {
		if (merchPoolList == null || merchPoolList.isEmpty()) {
			ContextUtil.putRespInfo(context, "ZZ", I18nUtil.getMessage("merch.pool.system.busy.try.later"));
			return null;
		}
		logger.info("4.10 过滤使用频率过高的商户");
		// 检查是否启用频率控制
		boolean frequencyControlEnabled = Config.isMerchPoolFrequencyControlEnabled();
		logger.info("频率控制状态：" + (frequencyControlEnabled ? "启用" : "未启用"));

		long currentTimeMillis = System.currentTimeMillis();
		List<MerchPoolBean> availableMerchList = merchPoolList;

		// 4.10.1 频率控制过滤（如果启用）
		if (frequencyControlEnabled && mccParamsList != null && !mccParamsList.isEmpty()) {
			logger.info("4.10.1 频率控制过滤（如果启用）");
			// 创建MCC参数映射，使用合并函数处理重复键：保留第一条记录
			Map<String, MerchMccParamsBean> mccParamsMap = mccParamsList.stream()
					.collect(Collectors.toMap(MerchMccParamsBean::getMccCode, param -> param, (existing, replacement) -> existing));

			// 过滤掉未释放的商户
			availableMerchList = merchPoolList.stream()
					.filter(merch -> {
						MerchMccParamsBean mccParam = mccParamsMap.get(merch.getMccCode());
						if (mccParam == null || mccParam.getLeftIntervalSec() == null || mccParam.getRightIntervalSec() == null) {
							return true;  // 无MCC参数配置，视为可用
						}
						boolean available = frequencyManager.isMerchantAvailable(
								merch.getDeviceId(), merch, mccParam, currentTimeMillis);
						if (!available) {
							logger.debug("商户[" + merch.getDeviceId() + "]被频率控制过滤");
						}
						return available;
					})
					.collect(Collectors.toList());

			logger.info("频率控制过滤后剩余商户数量：" + availableMerchList.size());
			if (availableMerchList.isEmpty()) {
				logger.warn("所有商户均未释放，无可用商户");
				ContextUtil.putRespInfo(context, "ZZ", I18nUtil.getMessage("merch.pool.system.busy.try.later"));
				return null;
			}
		}

		// 4.10.2 权重计算与加权随机选择
		MerchPoolBean selected;
		if (frequencyControlEnabled) {
			logger.info("4.10.2 启用频率控制->权重计算");
			int weightWindowSec = Config.getMerchPoolFrequencyWeightWindowSec();
			selected = selectByWeight(availableMerchList, currentTimeMillis, weightWindowSec);

			if (selected == null) {
				logger.info("4.10.2.1 加权选择失败，使用简单随机");
				selected = selectMerchantByRandom(availableMerchList);
			}else{
				logger.info("4.10.2.2 加权选择成功");
				logger.info("加权方式选中商户，deviceId：" + selected.getDeviceId() +
						"，MCC名称：" + selected.getMccName() +
						"，MCC码：" + selected.getMccCode());
				PrintUtils.printAsKeyValue(selected, "deviceId", "mccCode", "addrCityCode", "addrDistrictCode",
						"totalDailyDate", "totalDailyAmount", "totalMonthlyDate", "totalMonthlyAmount", "mccName");
			}
		} else {
			// 未启用频率控制，使用原来的随机逻辑
			logger.info("4.10.2.3未启用频率控制，使用原来的随机逻辑");
			selected = selectMerchantByRandom(availableMerchList);
		}

		// 4.10.3 记录商户使用（如果启用频率控制）
		logger.info("4.10.3 记录商户使用（如果启用频率控制),业务意图：随机化间隔时间避免多张卡同时抢夺同一商户");
		if (frequencyControlEnabled && mccParamsList != null) {
			// 使用合并函数处理重复键：保留第一条记录
			Map<String, MerchMccParamsBean> mccParamsMap = mccParamsList.stream()
					.collect(Collectors.toMap(MerchMccParamsBean::getMccCode, param -> param, (existing, replacement) -> existing));
			MerchMccParamsBean mccParam = mccParamsMap.get(selected.getMccCode());
			if (mccParam != null && mccParam.getLeftIntervalSec() != null && mccParam.getRightIntervalSec() != null) {
				frequencyManager.recordMerchantUsage(
						selected.getDeviceId(), selected.getMccCode(), mccParam, currentTimeMillis);
			}
		}

		return selected;
	}

	/**
	 * 根据权重选择商户（权重越低，被选中概率越高）
	 * 使用正态分布权重法
	 *
	 * @param merchList 商户列表
	 * @param currentTimeMillis 当前时间戳
	 * @param windowSec 统计时间窗口(秒)
	 * @return 选中的商户
	 */
	private MerchPoolBean selectByWeight(List<MerchPoolBean> merchList, long currentTimeMillis, int windowSec) {
		if (merchList == null || merchList.isEmpty()) {
			return null;
		}
		logger.info("权重选择商户（权重越低，被选中概率越高）使用正态分布权重法");
		// 计算每个商户的权重
		List<MerchantWithWeight> weightedList = new ArrayList<>();
		for (MerchPoolBean merch : merchList) {
			int weight = frequencyManager.getMerchantWeight(merch.getDeviceId(), currentTimeMillis, windowSec);
			// 反转权重：权重越高，选择概率越低
			// 使用公式：selectionWeight = maxWeight - weight + 1
			int maxWeight = Config.getMerchPoolFrequencyWeightMax();
			int selectionWeight = maxWeight - weight + 1;
			weightedList.add(new MerchantWithWeight(merch, selectionWeight));

			logger.debug("商户[" + merch.getDeviceId() + "]使用权重：" + weight + "，选择权重：" + selectionWeight);
		}

		// 计算总权重
		int totalWeight = weightedList.stream().mapToInt(m -> m.weight).sum();
		if (totalWeight <= 0) {
			logger.warn("总权重为0，使用平均权重");
			totalWeight = weightedList.size();
			for (MerchantWithWeight m : weightedList) {
				m.weight = 1;
			}
		}

		// 加权随机选择
		Random random = new Random();
		int randomValue = random.nextInt(totalWeight);
		int cumulativeWeight = 0;

		for (MerchantWithWeight merchantWithWeight : weightedList) {
			cumulativeWeight += merchantWithWeight.weight;
			if (randomValue < cumulativeWeight) {
				logger.info("加权选择：随机值=" + randomValue + "，累计权重=" + cumulativeWeight +
						"，选中商户[" + merchantWithWeight.merchant.getDeviceId() + "]");
				return merchantWithWeight.merchant;
			}
		}

		// 理论上不会走到这里，但作为保底返回最后一个
		return weightedList.get(weightedList.size() - 1).merchant;
	}

	/**
	 * 商户权重内部类
	 */
	private static class MerchantWithWeight {
		MerchPoolBean merchant;
		int weight;

		MerchantWithWeight(MerchPoolBean merchant, int weight) {
			this.merchant = merchant;
			this.weight = weight;
		}
	}
}
