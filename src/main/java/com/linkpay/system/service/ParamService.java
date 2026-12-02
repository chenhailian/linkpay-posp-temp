package com.linkpay.system.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.linkpay.context.AppRuntime;
import org.apache.commons.logging.Log;

import com.alibaba.fastjson2.JSONObject;

import com.linkpay.framework.service.AbstractService;
import com.linkpay.framework.util.StrUtil;
import com.linkpay.system.bean.ParamBean;
import com.linkpay.system.dao.ParamDao;

/**
 * @项目: framework
 * @说明: 参数维护的的业务层<br/>
 * @作者: CHAN
 * @时间: 2020-6-18 上午12:41:17
 */
public class ParamService extends AbstractService<ParamBean, ParamDao> {

	/**
	 * 构造方法
	 */
	public ParamService(Log logger) {
		super(logger);
	}

	/**
	 * 通过参数代码获取参数维护信息
	 *
	 * @param param
	 * @return
	 * @throws SQLException
	 */
	public List<ParamBean> listByCode(String... param) throws SQLException {
		logger.info("根据参数代码集合获取参数信息:" + Arrays.toString(param));
		List<ParamBean> data = dao.listByCode(param);
		logger.info("查询到[" + data.size() + "]条参数信息");
		return data;
	}

	/**
	 * 通过参数代码获取参数维护信息
	 *
	 * @param param
	 * @return
	 * @throws SQLException
	 */
	public Map<String, String> mapByCode(String... param) throws SQLException {
		List<ParamBean> data = listByCode(param);
		Map<String, String> map = new HashMap<String, String>();
		for (ParamBean bean : data) {
			logger.info("[" + bean.getParamCode() + "] ==> [" + bean.getParamValue() + "]");
			map.put(bean.getParamCode(), bean.getParamValue());
		}
		return map;
	}

	/**
	 * 查询所有的参数信息
	 *
	 * @return
	 * @throws SQLException
	 */
	public Map<String, String> mapAllCode() throws SQLException {
		List<ParamBean> data = listByParam(new HashMap<String, Object>());
		Map<String, String> map = new HashMap<String, String>();
		for (ParamBean bean : data) {
			map.put(bean.getParamCode(), bean.getParamValue());
		}
		return map;
	}

	/**
	 * 通过参数代码获取参数维护信息
	 *
	 * @param prefix
	 * @return
	 * @throws SQLException
	 */
	public List<ParamBean> listByPrefix(String prefix) throws SQLException {
		logger.info("根据参数代码前缀[" + prefix + "]获取参数信息");
		List<ParamBean> data = dao.listByPrefix(prefix);
		logger.info("查询到[" + data.size() + "]条参数信息");
		return data;
	}

	/**
	 * 通过参数代码前缀获取参数维护信息
	 *
	 * @param prefix
	 * @return
	 * @throws SQLException
	 */
	public Map<String, String> mapByPrefix(String prefix) throws SQLException {
		List<ParamBean> data = listByPrefix(prefix);
		Map<String, String> map = new HashMap<String, String>();
		for (ParamBean bean : data) {
			logger.info("[" + bean.getParamCode() + "] ==> [" + bean.getParamValue() + "]");
			map.put(bean.getParamCode(), bean.getParamValue());
		}
		return map;
	}

	/**
	 * 根据参数名获取参数信息
	 *
	 * @param paramCode
	 *            参数名
	 * @return
	 * @throws Exception
	 */
	public ParamBean getByCode(String paramCode) throws SQLException {
		ParamBean bean = dao.getByCode(AppRuntime.getModuleName(), paramCode);
//		logger.info("Get Parameters By Code[" + paramCode + "]" + "[" + bean.getParamValue() + "]");
		return bean;
	}


	public ParamBean getByCodeEx(String paramCode) throws SQLException {
		ParamBean bean = dao.getByCodeEx(paramCode);
		logger.info("Get Parameters By CodeEx[" + paramCode + "]" + "[" + bean.getParamValue() + "]");
		return bean;
	}

	/**
	 * 获取String类型的参数值
	 *
	 * @param paramCode
	 *            参数代码
	 * @return
	 * @throws SQLException
	 */
	public String getStringByCode(String paramCode) throws SQLException {
		return getStringByCode(paramCode, "");
	}


	/**
	 * 获取String类型的参数值
	 *
	 * @param paramCode
	 *            参数代码
	 * @return
	 * @throws SQLException
	 */
	public String getStringByCodeEx(String paramCode) throws SQLException {
		return getStringByCodeEx(paramCode, "");
	}

	/**
	 * 获取String类型的参数值
	 *
	 * @param paramCode
	 *            参数代码
	 * @param defaultValue
	 *            默认值
	 * @return
	 * @throws SQLException
	 */
	public String getStringByCode(String paramCode, String defaultValue) throws SQLException {
		ParamBean bean = getByCode(paramCode);
		if (bean == null) {
			return defaultValue;
		} else {
			return bean.getParamValue();
		}
	}


	public String getStringByCodeEx(String paramCode, String defaultValue) throws SQLException {
		ParamBean bean = getByCodeEx(paramCode);
		if (bean == null) {
			return defaultValue;
		} else {
			return bean.getParamValue();
		}
	}

	/**
	 * 获取Integer类型的参数值
	 *
	 * @param paramCode
	 *            参数代码
	 * @return
	 * @throws SQLException
	 */
	public Integer getIntegerByCode(String paramCode) throws SQLException {
		return getIntegerByCode(paramCode, Integer.valueOf(0));
	}

	/**
	 * 获取Integer类型的参数值
	 *
	 * @param paramCode
	 *            参数代码
	 * @param defaultValue
	 *            默认值
	 * @return
	 * @throws SQLException
	 */
	public Integer getIntegerByCode(String paramCode, Integer defaultValue) throws SQLException {
		ParamBean bean = getByCode(paramCode);
		if (bean == null) {
			return defaultValue;
		} else {
			String value = bean.getParamValue();
			if (!StrUtil.isEmpty(value) && StrUtil.isInteger(value)) {
				return Integer.valueOf(value);
			} else {
				return defaultValue;
			}
		}
	}

	/**
	 * 获取BigDecimal类型的参数值
	 *
	 * @param paramCode
	 *            参数代码
	 * @return
	 * @throws SQLException
	 */
	public BigDecimal getBigDecimalByCode(String paramCode) throws SQLException {
		return getBigDecimalByCode(paramCode, BigDecimal.ZERO);
	}

	/**
	 * 获取BigDecimal类型的参数值
	 *
	 * @param paramCode
	 *            参数代码
	 * @param defaultValue
	 *            默认值
	 * @return
	 * @throws SQLException
	 */
	public BigDecimal getBigDecimalByCode(String paramCode, BigDecimal defaultValue) throws SQLException {
		ParamBean bean = getByCode(paramCode);
		if (bean == null) {
			return defaultValue;
		} else {
			String value = bean.getParamValue();
			if (!StrUtil.isEmpty(value) && StrUtil.isBigDecimal(value)) {
				return new BigDecimal(value);
			} else {
				return defaultValue;
			}
		}
	}

	/**
	 * 获取Boolean类型的参数值
	 *
	 * @param paramCode
	 *            参数代码
	 * @return
	 * @throws SQLException
	 */
	public boolean getBooleanByCode(String paramCode) throws SQLException {
		return getBooleanByCode(paramCode, false);
	}

	/**
	 * 获取Boolean类型的参数值
	 *
	 * @param paramCode
	 *            参数代码
	 * @param defaultValue
	 *            默认值
	 * @return
	 * @throws SQLException
	 */
	public boolean getBooleanByCode(String paramCode, boolean defaultValue) throws SQLException {
		ParamBean bean = getByCode(paramCode);
		if (bean == null) {
			return defaultValue;
		} else {
			String value = bean.getParamValue();
			if (!StrUtil.isEmpty(value)) {
				return Boolean.parseBoolean(value);
			} else {
				return defaultValue;
			}
		}
	}

	/**
	 * 获取JSON类型的参数值
	 *
	 * @param paramCode
	 *            参数代码
	 * @return
	 * @throws SQLException
	 */
	public JSONObject getJsonByCode(String paramCode) throws SQLException {
		return JSONObject.parseObject(getStringByCode(paramCode, "{}"));
	}

	/**
	 * 获取JSON类型的参数值
	 *
	 * @param paramCode
	 *            参数代码
	 * @param defaultValue
	 *            默认值
	 * @return
	 * @throws SQLException
	 */
	public JSONObject getJsonByCode(String paramCode, JSONObject defaultValue) throws SQLException {
		ParamBean bean = getByCode(paramCode);
		if (bean == null) {
			return defaultValue;
		} else {
			if(StrUtil.isEmpty(bean.getParamValue())){
				return defaultValue;
			}else{
				return JSONObject.parseObject(bean.getParamValue());
			}
		}
	}

	/**
	 * 更新参数信息
	 *
	 * @param paramCode
	 *            参数名
	 * @param paramValue
	 *            参数值
	 * @return
	 * @throws SQLException
	 */
	public int updateByCode(String paramCode, String paramValue) throws SQLException {
		Date date = new Date();
		String updateTime = FULL_FORMAT.format(date);
		logger.info("根据参数代码[" + paramCode + "]更新参数值[" + paramValue + "]");
		int result = dao.updateByCode(paramCode, paramValue, updateTime);
		logger.info("参数更新完成[" + result + "]");
		return result;
	}

}
