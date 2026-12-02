package com.linkpay.merchpool.dao;

import java.sql.SQLException;
import java.util.List;

import org.apache.commons.logging.Log;

import com.linkpay.framework.dao.AbstractDao;
import com.linkpay.merchpool.bean.MerchMccParamsBean;

/**
 * MCC码参数配置持久层
 *
 * @project linkpay-posp-merch-pool
 * @author CHAN
 * @date 2026-01-21
 */
public class MerchMccParamsDao extends AbstractDao<MerchMccParamsBean> {

	/**
	 * 构造方法
	 */
	public MerchMccParamsDao(Log logger) {
		super(logger);
	}

	/**
	 * 根据mccCode删除记录
	 *
	 * @param mccCode MCC码
	 * @return 删除的行数
	 * @throws SQLException
	 */
	public int deleteByMccCode(String mccCode) throws SQLException {
		return super.delete("deleteByMccCode", mccCode);
	}

	/**
	 * 根据mccCode更新记录
	 *
	 * @param bean MCC参数实体
	 * @return 更新的行数
	 * @throws SQLException
	 */
	public int updateByMccCode(MerchMccParamsBean bean) throws SQLException {
		return super.update("updateByMccCode", bean);
	}

	/**
	 * 根据mccCode查询记录
	 *
	 * @param mccCode MCC码
	 * @return MCC参数实体
	 * @throws SQLException
	 */
	public MerchMccParamsBean getByMccCode(String mccCode) throws SQLException {
		return (MerchMccParamsBean) super.get("getByMccCode", mccCode);
	}

	/**
	 * 查询所有MCC参数记录
	 *
	 * @return MCC参数列表
	 * @throws SQLException
	 */
	@SuppressWarnings("unchecked")
	public List<MerchMccParamsBean> listAll() throws SQLException {
		return (List<MerchMccParamsBean>) super.list("listAll", null);
	}

	/**
	 * 查询所有ChannelCode下的参数记录
	 *
	 * @return MCC参数列表
	 * @throws SQLException
	 */
	@SuppressWarnings("unchecked")
	public List<MerchMccParamsBean> listByChannelCode(String channelCode) throws SQLException {
		return (List<MerchMccParamsBean>) super.list("listByChannelCode", channelCode);
	}

	/**
	 * 根据MCC码列表查询参数记录
	 *
	 * @param mccCodes MCC码列表
	 * @return MCC参数列表
	 * @throws SQLException
	 */
	@SuppressWarnings("unchecked")
	public List<MerchMccParamsBean> listByMccCodes(List<String> mccCodes) throws SQLException {
		return (List<MerchMccParamsBean>) super.list("listByMccCodes", mccCodes);
	}
}
