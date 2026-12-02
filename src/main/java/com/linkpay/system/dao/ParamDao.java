package com.linkpay.system.dao;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;

import com.linkpay.framework.dao.AbstractDao;
import com.linkpay.system.bean.ParamBean;

/**
 * @项目: framework
 * @说明: 参数管理的持久层<br/>
 * @作者: CHAN
 * @时间: 2020-6-18 上午12:34:34
 */
public class ParamDao extends AbstractDao<ParamBean> {

	/**
	 * 构造方法
	 */
	public ParamDao(Log logger) {
		super(logger);
	}

	/**
	 * 通过参数代码获取参数维护信息
	 *
	 * @param param
	 * @return
	 * @throws SQLException
	 */
	@SuppressWarnings("unchecked")
	public List<ParamBean> listByCode(String... param) throws SQLException {
		return (List<ParamBean>) super.list("listByCode", param);
	}

	/**
	 * 通过参数代码前缀获取参数维护信息
	 *
	 * @param prefix
	 * @return
	 * @throws SQLException
	 */
	@SuppressWarnings("unchecked")
	public List<ParamBean> listByPrefix(String prefix) throws SQLException {
		return (List<ParamBean>) super.list("listByPrefix", prefix);
	}

	/**
	 * 根据参数名获取参数信息
	 *
	 * @param sqlSession
	 * @param paramCode
	 *            参数名
	 * @return
	 * @throws SQLException
	 */
	public ParamBean getByCode(String moduleName, String paramCode) throws SQLException {
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("moduleName", moduleName);
		param.put("paramCode", paramCode);
		return (ParamBean) super.get("getByCode", param);
	}

	public ParamBean getByCodeEx(String paramCode) throws SQLException {
		return (ParamBean) super.get("getByCodeEx", paramCode);
	}



	/**
	 * 更新参数信息
	 *
	 * @param paramCode
	 *            参数名
	 * @param paramValue
	 *            参数值
	 * @param updateTime
	 *            更新时间
	 * @return
	 * @throws SQLException
	 */
	public int updateByCode(String paramCode, String paramValue, String updateTime) throws SQLException {
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("paramCode", paramCode);
		param.put("paramValue", paramValue);
		param.put("updateTime", updateTime);
		return super.update("updateByCode", param);
	}
}
