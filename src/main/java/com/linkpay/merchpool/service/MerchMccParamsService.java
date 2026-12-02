package com.linkpay.merchpool.service;

import java.sql.SQLException;
import java.util.List;

import org.apache.commons.logging.Log;

import com.linkpay.framework.service.AbstractService;
import com.linkpay.merchpool.bean.MerchMccParamsBean;
import com.linkpay.merchpool.dao.MerchMccParamsDao;

/**
 * MCC码参数配置业务层
 *
 * @project linkpay-posp-merch-pool
 * @author CHAN
 * @date 2026-01-21
 */
public class MerchMccParamsService extends AbstractService<MerchMccParamsBean, MerchMccParamsDao> {

	/**
	 * 构造方法
	 */
	public MerchMccParamsService(Log logger) {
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
		logger.info("根据mccCode[" + mccCode + "]删除MCC参数记录");
		int result = dao.deleteByMccCode(mccCode);
		logger.info("删除MCC参数记录完成，影响行数：" + result);
		return result;
	}

	/**
	 * 根据mccCode更新记录
	 *
	 * @param bean MCC参数实体
	 * @return 更新的行数
	 * @throws SQLException
	 */
	public int updateByMccCode(MerchMccParamsBean bean) throws SQLException {
		logger.info("根据mccCode[" + bean.getMccCode() + "]更新MCC参数记录");
		int result = dao.updateByMccCode(bean);
		logger.info("更新MCC参数记录完成，影响行数：" + result);
		return result;
	}

	/**
	 * 根据mccCode查询记录
	 *
	 * @param mccCode MCC码
	 * @return MCC参数实体
	 * @throws SQLException
	 */
	public MerchMccParamsBean getByMccCode(String mccCode) throws SQLException {
		logger.info("根据mccCode[" + mccCode + "]查询MCC参数记录");
		MerchMccParamsBean bean = dao.getByMccCode(mccCode);
		logger.info("查询结果：" + bean);
		return bean;
	}

	/**
	 * 查询所有ChannelCode参数记录
	 *
	 * @return MCC参数列表
	 * @throws SQLException
	 */
	public List<MerchMccParamsBean> listByChannelCode(String channelCode) throws SQLException {
		logger.info("查询" + channelCode + "通道下所有MCC参数记录");
		List<MerchMccParamsBean> list = dao.listByChannelCode(channelCode);
		logger.info("查询" + channelCode + "通道下所有MCC参数记录" + (list != null ? list.size() : 0));
		return list;
	}

	/**
	 * 查询所有MCC参数记录
	 *
	 * @return MCC参数列表
	 * @throws SQLException
	 */
	public List<MerchMccParamsBean> listAll() throws SQLException {
		logger.info("查询所有MCC参数记录");
		List<MerchMccParamsBean> list = dao.listAll();
		logger.info("查询到MCC参数记录数：" + (list != null ? list.size() : 0));
		return list;
	}

	/**
	 * 根据MCC码列表查询参数记录
	 *
	 * @param mccCodes MCC码列表
	 * @return MCC参数列表
	 * @throws SQLException
	 */
	public List<MerchMccParamsBean> listByMccCodes(List<String> mccCodes) throws SQLException {
		logger.info("根据MCC码列表查询MCC参数记录，MCC码列表：" + mccCodes);
		List<MerchMccParamsBean> list = dao.listByMccCodes(mccCodes);
		logger.info("查询到MCC参数记录数：" + (list != null ? list.size() : 0));
		return list;
	}
}
