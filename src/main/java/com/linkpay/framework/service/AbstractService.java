package com.linkpay.framework.service;

import java.lang.reflect.Constructor;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.logging.Log;
import org.apache.ibatis.session.SqlSession;

import com.linkpay.framework.bean.AbstractBean;
import com.linkpay.framework.dao.AbstractDao;
import com.linkpay.framework.util.MyBatisUtil;

/**
 * @项目: framework
 * @说明: 业务层的抽象类<br/>
 * @作者: CHAN
 * @时间: 2020-6-17 下午7:46:37
 */
@SuppressWarnings("rawtypes")
public abstract class AbstractService<T extends AbstractBean, V extends AbstractDao> {

	/**
	 * 日志对象
	 */
	protected Log logger;
	/**
	 * 持久层
	 */
	protected V dao = null;
	/**
	 * 日期时间格式
	 */
	protected SimpleDateFormat FULL_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
	/**
	 * 日期格式
	 */
	protected SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
	/**
	 * 时间格式
	 */
	protected SimpleDateFormat TIME_FORMAT = new SimpleDateFormat("HH:mm:ss");

	/**
	 * 构造方法
	 *
	 * @param logger
	 *            日志对象
	 */
	public AbstractService(Log logger) {
		this.logger = logger;
		dao = getDao(logger);
	}

	@SuppressWarnings("unchecked")
	protected V getDao(Log logger) {
		try {
			Type type = this.getClass().getGenericSuperclass();
			ParameterizedType paramType = (ParameterizedType) type;
			Type[] typeArray = paramType.getActualTypeArguments();
			Class<V> daoClazz = (Class<V>) typeArray[1];
			Constructor<V> constructor = daoClazz.getConstructor(Log.class);
			return constructor.newInstance(logger);
		} catch (Exception e) {
			logger.error("DAO初始化失败", e);
			return null;
		}
	}

	/**
	 * <p>
	 * 对单表进行新增操作
	 * </p>
	 *
	 * @param bean
	 *            AbstractBean对象。
	 * @return 返回新增的行数
	 * @throws SQLException
	 */
	@SuppressWarnings("unchecked")
	public int insert(T bean) throws SQLException {
		return dao.insert(bean);
	}

	/**
	 * <p>
	 * 对单表进行批量新增操作
	 * </p>
	 *
	 * @param bean
	 *            AbstractBean对象的集合。
	 * @return 返回新增的行数
	 * @throws SQLException
	 */
	@SuppressWarnings("unchecked")
	public int insert(SqlSession sqlSession, T bean) throws SQLException {
		return dao.insert(sqlSession, bean);
	}

	/**
	 * <p>
	 * 对单表进行批量新增操作
	 * </p>
	 *
	 * @param data
	 *            AbstractBean对象的集合。
	 * @return 返回新增的行数
	 * @throws SQLException
	 */
	@SuppressWarnings("unchecked")
	public int insert(SqlSession sqlSession, List<T> data) throws SQLException {
		return dao.insert(sqlSession, data);
	}

	/**
	 * <p>
	 * 对单表进行批量新增操作
	 * </p>
	 *
	 * @param data
	 *            AbstractBean对象的集合。
	 * @return 返回新增的行数
	 * @throws SQLException
	 */
	@SuppressWarnings("unchecked")
	public int insert(List<T> data) throws SQLException {
		return dao.insert(data);
	}

	/**
	 * <p>
	 * 对单表进行删除操作
	 * </p>
	 *
	 * @param sqlSession
	 *            SqlSession对象
	 * @param id
	 *            Integer类型的ID字段。
	 * @return 返回删除的行数
	 */
	public int delete(SqlSession sqlSession, Integer id) throws SQLException {
		return dao.delete(sqlSession, id);
	}

	/**
	 * <p>
	 * 对单表进行删除操作
	 * </p>
	 *
	 * @param id
	 *            Integer类型的ID字段。
	 * @return 返回删除的行数
	 */
	public int delete(Integer id) throws SQLException {
		return dao.delete(id);
	}

	/**
	 * <p>
	 * 对单表进行删除操作
	 * </p>
	 *
	 * @param sqlSession
	 *            SqlSession对象
	 * @param idList
	 *            Integer类型的ID集合。
	 * @return 返回删除的行数
	 */
	@SuppressWarnings("unchecked")
	public int delete(SqlSession sqlSession, List<Integer> idList) throws SQLException {
		return dao.delete(sqlSession, idList);
	}

	/**
	 * <p>
	 * 对单表进行删除操作
	 * </p>
	 *
	 * @param idList
	 *            Integer类型的ID集合。
	 * @return 返回删除的行数
	 */
	@SuppressWarnings("unchecked")
	public int delete(List<Integer> idList) throws SQLException {
		return dao.delete(idList);
	}

	/**
	 * <p>
	 * 对单表进行修改操作
	 * </p>
	 *
	 * @param sqlSession
	 *            SqlSession对象
	 * @param bean
	 *            AbstractBean对象
	 * @return 返回修改的行数
	 */
	@SuppressWarnings("unchecked")
	public int update(SqlSession sqlSession, T bean) throws SQLException {
		return dao.update(sqlSession, bean);
	}

	/**
	 * <p>
	 * 对单表进行修改操作
	 * </p>
	 *
	 * @param bean
	 *            AbstractBean对象
	 * @return 返回修改的行数
	 */
	@SuppressWarnings("unchecked")
	public int update(T bean) throws SQLException {
		return dao.update(bean);
	}

	/**
	 * <p>
	 * 对单表进行修改操作
	 * </p>
	 *
	 * @param sqlSession
	 *            SqlSession对象
	 * @param data
	 *            AbstractBean对象集合
	 * @return 返回修改的行数
	 */
	@SuppressWarnings("unchecked")
	public int[] update(SqlSession sqlSession, List<T> data) throws SQLException {
		return dao.update(sqlSession, data);
	}

	/**
	 * <p>
	 * 对单表进行修改操作
	 * </p>
	 *
	 * @param sqlId
	 *            MyBatis配置文件中的SQL-ID
	 * @param data
	 *            AbstractBean对象集合
	 * @return 返回修改的行数
	 */
	@SuppressWarnings("unchecked")
	public int[] update(List<T> data) throws SQLException {
		return dao.update(data);
	}

	/**
	 * 批量更新表中的数据
	 *
	 * @param existData
	 *            数据库中已经存在的数据
	 * @param processData
	 *            本次操作需要修改的数据
	 * @param inter
	 *            MultiUpdateInter对象
	 * @see BatchUpdateInter
	 * @return
	 * @throws SQLException
	 */
	public int update(List<T> existData, List<T> processData, BatchUpdateInter inter) throws SQLException, Exception {
		SqlSession sqlSession = null;
		try {
			sqlSession = MyBatisUtil.sqlSessionFactory.openSession();
			int result = update(sqlSession, existData, processData, inter);
			sqlSession.commit();
			return result;
		} catch (SQLException e) {
			if (sqlSession != null) {
				try {
					sqlSession.rollback();
				} catch (Exception rollbackEx) {
					logger.error("回滚事务失败", rollbackEx);
				}
			}
			logger.error("修改数据失败", e);
			throw new SQLException("修改数据失败");
		} catch (Exception e) {
			if (sqlSession != null) {
				try {
					sqlSession.rollback();
				} catch (Exception rollbackEx) {
					logger.error("回滚事务失败", rollbackEx);
				}
			}
			throw e;
		} finally {
			if (sqlSession != null) {
				try {
					sqlSession.close();
				} catch (Exception closeEx) {
					logger.error("关闭连接失败", closeEx);
				}
			}
		}
	}

	/**
	 * 批量更新表中的数据
	 *
	 * @param sqlSession
	 *            SqlSession对象
	 * @param existData
	 *            数据库中已经存在的数据
	 * @param processData
	 *            本次操作需要修改的数据
	 * @param inter
	 *            MultiUpdateInter对象
	 * @see BatchUpdateInter
	 * @return
	 * @throws SQLException
	 */
	@SuppressWarnings("unchecked")
	public int update(SqlSession sqlSession, List<T> existData, List<T> processData, BatchUpdateInter inter) throws SQLException, Exception {
		/** List转Map，便于处理 **/
		Map<String, T> existMap = new HashMap<String, T>();
		for (T bean : existData) {
			existMap.put(inter.getKey(bean), bean);
		}

		/** 初始化需要进行处理(增删改)的信息 **/
		List<T> insertData = new ArrayList<T>();// 需要新增的数据集合
		List<T> updateData = new ArrayList<T>();// 需要修改的数据集合
		List<Integer> deleteData = new ArrayList<Integer>();// 需要删除的ID集合
		List<String> keyList = new ArrayList<String>();// 数据集合唯一标识集合(避免重复设置)

		try{
			/** 构造需要新增和修改的数据信息 **/
			for (int i = 0; i < processData.size(); i++) {
				T bean = processData.get(i);
				String key = inter.getKey(bean);
				if (existMap.containsKey(key)) {
					T temp = existMap.get(key);
					int id = inter.getId(temp);
					inter.setId(bean, id);
					updateData.add(bean);
					existMap.remove(key);
					logger.debug("预修改" + inter.memo() + "信息==>" + bean);
				} else {
					insertData.add(bean);
					logger.debug("预新增" + inter.memo() + "信息==>" + bean);
				}
				if (keyList.contains(key)) {
					logger.error("重复的唯一标识 ==> " + key);
					throw new Exception("数据重复设置");
				}
				keyList.add(key);
			}

			/** 构造需要删除的数据信息 **/
			if (existMap.size() > 0) {
				Set<String> set = existMap.keySet();
				Iterator<String> it = set.iterator();
				while (it.hasNext()) {
					String key = it.next();
					T bean = existMap.get(key);
					logger.debug("预删除" + inter.memo() + "信息==>" + bean);
					deleteData.add(inter.getId(bean));
				}
			}

			/** 执行增删改操作 **/
			int result = 0;
			if (updateData.size() > 0) {
				logger.debug("需要修改[" + updateData.size() + "]条" + inter.memo() + "信息");
				for (T bean : updateData) {
					result += dao.update(sqlSession, bean);
				}
			}
			if (insertData.size() > 0) {
				logger.debug("需要新增[" + insertData.size() + "]条" + inter.memo() + "信息");
				result += dao.insert(sqlSession, insertData);
			}
			if (deleteData.size() > 0) {
				logger.debug("需要删除[" + deleteData.size() + "]条" + inter.memo() + "信息");
				result += dao.delete(sqlSession, deleteData);
			}
			return result;
		}catch(Exception e){
			throw e;
		}finally{
			existMap.clear();
			insertData.clear();
			updateData.clear();
			deleteData.clear();
			keyList.clear();
			existMap = null;
			insertData = null;
			updateData = null;
			deleteData = null;
			keyList = null;
		}
	}

	/**
	 * <p>
	 * 对单表进行修改操作
	 * </p>
	 *
	 * @param sqlSession
	 *            SqlSession对象
	 * @param param
	 *            数据集合
	 * @return 返回修改的行数
	 */
	@SuppressWarnings("unchecked")
	public int updateStatus(SqlSession sqlSession, Map<String, Object> param) throws SQLException {
		return dao.updateStatus(sqlSession, param);
	}

	/**
	 * <p>
	 * 对单表进行状态修改操作
	 * </p>
	 *
	 * @param param
	 *            数据集合
	 * @return 返回修改的行数
	 */
	@SuppressWarnings("unchecked")
	public int updateStatus(Map<String, Object> param) throws SQLException {
		return dao.updateStatus(param);
	}

	/**
	 * <p>
	 * 对单表进行查询操作
	 * </p>
	 *
	 * @param sqlSession
	 *            SqlSession对象
	 * @param param
	 *            Map<String, Object>对象
	 * @param page
	 *            页码
	 * @param pageSize
	 *            每页的记录数
	 * @return 一般返回List<AbstractBean>对象。
	 */
	@SuppressWarnings("unchecked")
	public List<T> listByPage(SqlSession sqlSession, Map<String, Object> param, Integer page, Integer pageSize) throws SQLException {
		return dao.listByPage(sqlSession, param, page, pageSize);
	}

	/**
	 * <p>
	 * 对单表进行查询操作
	 * </p>
	 *
	 * @param param
	 *            Map<String, Object>对象
	 * @param page
	 *            页码
	 * @param pageSize
	 *            每页的记录数
	 * @return 一般返回List<AbstractBean>对象。
	 */
	@SuppressWarnings("unchecked")
	public List<T> listByPage(Map<String, Object> param, Integer page, Integer pageSize) throws SQLException {
		return dao.listByPage(param, page, pageSize);
	}

	/**
	 * <p>
	 * 对单表进行查询操作
	 * </p>
	 *
	 * @param sqlSession
	 *            SqlSession对象
	 * @param param
	 *            Map<String, Object>对象
	 * @return 一般返回List<AbstractBean>对象。
	 */
	@SuppressWarnings("unchecked")
	public List<T> listByParam(SqlSession sqlSession, Map<String, Object> param) throws SQLException {
		return dao.listByParam(sqlSession, param);
	}

	/**
	 * <p>
	 * 对单表进行查询操作
	 * </p>
	 *
	 * @param param
	 *            Map<String, Object>对象
	 * @return 一般返回List<AbstractBean>对象。
	 */
	@SuppressWarnings("unchecked")
	public List<T> listByParam(Map<String, Object> param) throws SQLException {
		return dao.listByParam(param);
	}

	/**
	 * <p>
	 * 对单表进行查询操作
	 * </p>
	 *
	 * @return 一般返回List<AbstractBean>对象。
	 */
	@SuppressWarnings("unchecked")
	public List<T> listByKey(Map<String, Object> param) throws SQLException {
		return dao.listByKey(param);
	}

	/**
	 * <p>
	 * 对单表进行查询操作
	 * </p>
	 *
	 * @param param
	 *            查询的参数,一般是HashMap<String, Object>对象;<br/>
	 *            但是也有String对象单参数查询。
	 * @return 一般返回List<AbstractBean>对象。
	 */
	@SuppressWarnings("unchecked")
	public Integer getByTotal(Map<String, Object> param) throws SQLException {
		return dao.getByTotal(param);
	}

	/**
	 * <p>
	 * 对单表进行查询操作
	 * </p>
	 *
	 * @param param
	 *            Map<String, Object>对象
	 * @return 一般返回Map<String, Object>对象。
	 */
	@SuppressWarnings("unchecked")
	public List listByStatics(Map<String, Object> param) throws SQLException {
		return dao.listByStatics(param);
	}

	/**
	 * <p>
	 * 对单表进行查询操作
	 * </p>
	 *
	 * @param id
	 *            数据表ID
	 * @return 一般返回AbstractBean对象。
	 */
	@SuppressWarnings("unchecked")
	public T getById(Integer id) throws SQLException {
		return (T) dao.getById(id);
	}

	/**
	 * <p>
	 * 对单表进行查询操作
	 * </p>
	 *
	 * @param idList
	 *            数据表ID集合
	 * @return 一般返回List<AbstractBean>对象。
	 */
	@SuppressWarnings("unchecked")
	public List<T> listById(List<Integer> idList) throws SQLException {
		return dao.listById(idList);
	}

}
