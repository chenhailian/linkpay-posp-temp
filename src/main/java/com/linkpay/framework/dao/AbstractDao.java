package com.linkpay.framework.dao;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;

import com.linkpay.framework.bean.AbstractBean;
import com.linkpay.framework.util.MyBatisUtil;

/**
 * @项目: framework
 * @说明: 持久层的抽象类<br/>
 * @作者: CHAN
 * @时间: 2020-6-17 下午7:18:14
 */
public abstract class AbstractDao<T extends AbstractBean> {

	/**
	 * 日志对象
	 */
	protected Log logger;
	/**
	 * 实现{@link AbstractDao}类的子类的包名
	 */
	protected String baseSqlId;
	/**
	 * 单批次的最大提交数
	 */
	private final int BATCH_COUNT = 1000;

	/**
	 * <b>抽象类中的构造方法</b>
	 *
	 * @param logger
	 *            日志对象
	 */
	public AbstractDao(Log logger) {
		this.logger = logger;
		this.baseSqlId = this.getClass().getName();
	}

	/**
	 * 获取SqlSessionFactory
	 *
	 * @return
	 */
	protected SqlSessionFactory getSqlSessionFactory() {
		return MyBatisUtil.sqlSessionFactory;
	}

	// /**
	// * <b>抽象类中的构造方法</b>
	// * <p>
	// * 该构造方法的目的是为了子类必须覆盖不带参数的构造方法。<br/>
	// * <font color='red'>必须通过不带参数的构造方法，传递baseSqlId值。</font>
	// * </p>
	// *
	// * @param logger
	// * 日志对象
	// * @param baseSqlId
	// * 实现{@link AbstractDao}类的子类的包名。<br/>
	// * 可以在子类中使用this.getClass().getName()获得。
	// */
	// public AbstractDao(Log logger, String baseSqlId) {
	// this.logger = logger;
	// this.baseSqlId = baseSqlId;
	// }

	/**
	 * <p>
	 * 对单表进行新增操作
	 * </p>
	 *
	 * @param sqlSession
	 *            SqlSession对象
	 * @param bean
	 *            AbstractBean对象。
	 * @return 返回新增的行数
	 */
	public int insert(SqlSession sqlSession, T bean) {
		return sqlSession.insert(baseSqlId + ".insert", bean);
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
	public int insert(T bean) throws SQLException {
		SqlSession sqlSession = null;
		try {
			sqlSession = getSqlSessionFactory().openSession();
			int result = insert(sqlSession, bean);
			sqlSession.commit();
			return result;
		} catch (Exception e) {
			if (sqlSession != null) {
				try {
					sqlSession.rollback();
				} catch (Exception rollbackEx) {
					logger.error("回滚事务失败", rollbackEx);
				}
			}
			logger.error("创建实体失败", e);
			throw new SQLException("创建实体失败");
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
	 * <p>
	 * 对单表进行批量新增操作
	 * </p>
	 *
	 * @param sqlSession
	 *            SqlSession对象
	 * @param data
	 *            AbstractBean对象的集合。
	 * @return 返回新增的行数
	 */
	public int insert(SqlSession sqlSession, List<T> data) {
		int dataCount = data.size();
		if (dataCount == 0) {
			return 0;
		}
		if (dataCount <= BATCH_COUNT) {
			int result = sqlSession.insert(baseSqlId + ".batchInsert", data);
			sqlSession.commit();
			return result;
		} else {
			int result = 0;
			List<T> singleData = new ArrayList<T>();
			int groupCount = dataCount / BATCH_COUNT;
			for (int i = 0; i < groupCount; i++) {
				for (int j = 0; j < BATCH_COUNT; j++) {
					singleData.add(data.get(i * BATCH_COUNT + j));
				}
				result += sqlSession.insert(baseSqlId + ".batchInsert", singleData);
				singleData.clear();
			}

			if (dataCount % BATCH_COUNT != 0) {
				for(int i = groupCount * BATCH_COUNT; i < dataCount;i++){
					singleData.add(data.get(i));
				}
				result += sqlSession.insert(baseSqlId + ".batchInsert", singleData);
				singleData.clear();
			}
			singleData = null;
			sqlSession.commit();
			return result;
		}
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
	public int insert(List<T> data) throws SQLException {
		SqlSession sqlSession = null;
		try {
			if (data.size() == 0) {
				return 0;
			}
			sqlSession = getSqlSessionFactory().openSession();
			return insert(sqlSession, data);
		} catch (Exception e) {
			if (sqlSession != null) {
				try {
					sqlSession.rollback();
				} catch (Exception rollbackEx) {
					logger.error("回滚事务失败", rollbackEx);
				}
			}
			logger.error("批量创建实体失败", e);
			throw new SQLException("批量创建实体失败");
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
	 * <p>
	 * 进行新增操作
	 * </p>
	 *
	 * @param sqlSession
	 *            SqlSession对象
	 * @param sqlId
	 *            MyBatis配置文件中的SQL-ID
	 * @param param
	 *            新增的参数
	 * @return 返回新增的行数
	 */
	protected int insert(SqlSession sqlSession, String sqlId, Object param) {
		return sqlSession.insert(baseSqlId + "." + sqlId, param);
	}

	/**
	 * <p>
	 * 进行新增操作
	 * </p>
	 *
	 * @param sqlId
	 *            MyBatis配置文件中的SQL-ID
	 * @param param
	 *            新增的参数
	 * @return 返回新增的行数
	 * @throws SQLException
	 */
	protected int insert(String sqlId, Object param) throws SQLException {
		SqlSession sqlSession = null;
		try {
			sqlSession = getSqlSessionFactory().openSession();
			int result = insert(sqlSession, sqlId, param);
			sqlSession.commit();
			return result;
		} catch (Exception e) {
			if (sqlSession != null) {
				try {
					sqlSession.rollback();
				} catch (Exception rollbackEx) {
					logger.error("回滚事务失败", rollbackEx);
				}
			}
			logger.error("批量创建实体失败", e);
			throw new SQLException("批量创建实体失败");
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
	public int delete(SqlSession sqlSession, Integer id) {
		return sqlSession.delete(baseSqlId + ".delete", id);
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
		SqlSession sqlSession = null;
		try {
			sqlSession = getSqlSessionFactory().openSession();
			int result = delete(sqlSession, id);
			sqlSession.commit();
			return result;
		} catch (Exception e) {
			if (sqlSession != null) {
				try {
					sqlSession.rollback();
				} catch (Exception rollbackEx) {
					logger.error("回滚事务失败", rollbackEx);
				}
			}
			logger.error("删除数据失败", e);
			throw new SQLException("删除数据失败");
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
	 * <p>
	 * 对单表进行批量删除操作
	 * </p>
	 *
	 * @param sqlSession
	 *            SqlSession对象
	 * @param idList
	 *            Integer类型的ID集合。
	 * @return 返回删除的行数
	 */
	public int delete(SqlSession sqlSession, List<Integer> idList) {
		return sqlSession.delete(baseSqlId + ".batchDelete", idList);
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
	public int delete(List<Integer> idList) throws SQLException {
		SqlSession sqlSession = null;
		try {
			if (idList.size() == 0) {
				return 0;
			}
			sqlSession = getSqlSessionFactory().openSession();
			int result = delete(sqlSession, idList);
			sqlSession.commit();
			return result;
		} catch (Exception e) {
			if (sqlSession != null) {
				try {
					sqlSession.rollback();
				} catch (Exception rollbackEx) {
					logger.error("回滚事务失败", rollbackEx);
				}
			}
			logger.error("批量删除数据失败", e);
			throw new SQLException("批量删除数据失败");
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
	 * <p>
	 * 对单表进行删除操作
	 * </p>
	 *
	 * @param sqlSession
	 *            SqlSession对象
	 * @param sqlId
	 *            MyBatis配置文件中的SQL-ID
	 * @param param
	 *            删除的参数
	 * @return 返回删除的行数
	 */
	protected int delete(SqlSession sqlSession, String sqlId, Object param) {
		return sqlSession.delete(baseSqlId + "." + sqlId, param);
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
	protected int delete(String sqlId, Object param) throws SQLException {
		SqlSession sqlSession = null;
		try {
			sqlSession = getSqlSessionFactory().openSession();
			int result = delete(sqlSession, sqlId, param);
			sqlSession.commit();
			return result;
		} catch (Exception e) {
			if (sqlSession != null) {
				try {
					sqlSession.rollback();
				} catch (Exception rollbackEx) {
					logger.error("回滚事务失败", rollbackEx);
				}
			}
			logger.error("批量删除数据失败", e);
			throw new SQLException("批量删除数据失败");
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
	public int update(SqlSession sqlSession, T bean) {
		return sqlSession.update(baseSqlId + ".update", bean);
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
	public int update(T bean) throws SQLException {
		SqlSession sqlSession = null;
		try {
			sqlSession = getSqlSessionFactory().openSession();
			int result = update(sqlSession, bean);
			sqlSession.commit();
			return result;
		} catch (Exception e) {
			if (sqlSession != null) {
				try {
					sqlSession.rollback();
				} catch (Exception rollbackEx) {
					logger.error("回滚事务失败", rollbackEx);
				}
			}
			logger.error("修改数据失败", e);
			throw new SQLException("修改数据失败");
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
	 * <p>
	 * 对单表进行修改操作
	 * </p>
	 *
	 * @param sqlSession
	 *            SqlSession对象
	 * @param sqlId
	 *            MyBatis配置文件中的SQL-ID
	 * @param data
	 *            AbstractBean对象集合
	 * @return 返回修改的行数
	 */
	public int[] update(SqlSession sqlSession, List<T> data) {
		int dataCount = data.size();
		if (dataCount == 0) {
			return new int[] {};
		}
		int[] result = new int[dataCount];
		for (int i = 0; i < dataCount; i++) {
			T bean = data.get(i);
			result[i] = update(sqlSession, bean);
		}
		return result;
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
	public int[] update(List<T> data) throws SQLException {
		SqlSession sqlSession = null;
		try {
			sqlSession = getSqlSessionFactory().openSession();
			int[] result = update(sqlSession, data);
			sqlSession.commit();
			return result;
		} catch (Exception e) {
			if (sqlSession != null) {
				try {
					sqlSession.rollback();
				} catch (Exception rollbackEx) {
					logger.error("回滚事务失败", rollbackEx);
				}
			}
			logger.error("批量修改数据失败", e);
			throw new SQLException("批量修改数据失败");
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
	public int update(SqlSession sqlSession, String sqlId, Map<String, Object> param) {
		return sqlSession.update(baseSqlId + "." + sqlId, param);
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
	public int update(String sqlId, Map<String, Object> param) throws SQLException {
		SqlSession sqlSession = null;
		try {
			sqlSession = getSqlSessionFactory().openSession();
			int result = update(sqlSession, sqlId, param);
			sqlSession.commit();
			return result;
		} catch (Exception e) {
			if (sqlSession != null) {
				try {
					sqlSession.rollback();
				} catch (Exception rollbackEx) {
					logger.error("回滚事务失败", rollbackEx);
				}
			}
			logger.error("修改数据失败", e);
			throw new SQLException("修改数据失败");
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
	public int updateStatus(SqlSession sqlSession, Map<String, Object> param) {
		return sqlSession.update(baseSqlId + ".updateStatus", param);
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
	public int updateStatus(Map<String, Object> param) throws SQLException {
		SqlSession sqlSession = null;
		try {
			sqlSession = getSqlSessionFactory().openSession();
			int result = updateStatus(sqlSession, param);
			sqlSession.commit();
			return result;
		} catch (Exception e) {
			if (sqlSession != null) {
				try {
					sqlSession.rollback();
				} catch (Exception rollbackEx) {
					logger.error("回滚事务失败", rollbackEx);
				}
			}
			logger.error("修改数据失败", e);
			throw new SQLException("修改数据失败");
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
	 * <p>
	 * 对单表进行修改操作
	 * </p>
	 *
	 * @param sqlSession
	 *            SqlSession对象
	 * @param sqlId
	 *            MyBatis配置文件中的SQL-ID
	 * @param param
	 *            修改的参数
	 * @return 返回修改的行数
	 */
	protected int update(SqlSession sqlSession, String sqlId, Object param) {
		return sqlSession.update(baseSqlId + "." + sqlId, param);
	}

	/**
	 * <p>
	 * 执行修改操作
	 * </p>
	 *
	 * @param sqlId
	 *            MyBatis配置文件中的SQL-ID
	 * @param param
	 *            数据集合
	 * @return 返回修改的行数
	 */
	protected int update(String sqlId, Object param) throws SQLException {
		SqlSession sqlSession = null;
		try {
			sqlSession = getSqlSessionFactory().openSession();
			int result = update(sqlSession, sqlId, param);
			sqlSession.commit();
			return result;
		} catch (Exception e) {
			if (sqlSession != null) {
				try {
					sqlSession.rollback();
				} catch (Exception rollbackEx) {
					logger.error("回滚事务失败", rollbackEx);
				}
			}
			logger.error("修改数据失败", e);
			throw new SQLException("修改数据失败");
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
	public List<T> listByPage(SqlSession sqlSession, Map<String, Object> param, Integer page, Integer pageSize) {
		param.put("startIndex", (page - 1) * pageSize);
		param.put("pageSize", pageSize);
		return sqlSession.selectList(baseSqlId + ".listByPage", param);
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
	public List<T> listByPage(Map<String, Object> param, Integer page, Integer pageSize) throws SQLException {
		SqlSession sqlSession = null;
		try {
			sqlSession = getSqlSessionFactory().openSession();
			return listByPage(sqlSession, param, page, pageSize);
		} catch (Exception e) {
			logger.error("查询数据失败", e);
			throw new SQLException("查询数据失败");
		} finally {
			if (sqlSession != null) {
				sqlSession.close();
			}
		}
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
	public List<T> listByParam(SqlSession sqlSession, Map<String, Object> param) {
		return sqlSession.selectList(baseSqlId + ".listByParam", param);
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
	public List<T> listByParam(Map<String, Object> param) throws SQLException {
		SqlSession sqlSession = null;
		try {
			sqlSession = getSqlSessionFactory().openSession();
			return listByParam(sqlSession, param);
		} catch (Exception e) {
			logger.error("查询数据失败", e);
			throw new SQLException("查询数据失败");
		} finally {
			if (sqlSession != null) {
				sqlSession.close();
			}
		}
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
	public List<T> listByKey(SqlSession sqlSession, Map<String, Object> param) {
		return sqlSession.selectList(baseSqlId + ".listByKey", param);
	}

	/**
	 * <p>
	 * 对单表进行查询操作
	 * </p>
	 *
	 * @return 一般返回List<AbstractBean>对象。
	 */
	public List<T> listByKey(Map<String, Object> param) throws SQLException {
		SqlSession sqlSession = null;
		try {
			sqlSession = getSqlSessionFactory().openSession();
			return listByKey(sqlSession, param);
		} catch (Exception e) {
			logger.error("查询数据失败", e);
			throw new SQLException("查询数据失败");
		} finally {
			if (sqlSession != null) {
				sqlSession.close();
			}
		}
	}

	/**
	 * <p>
	 * 对单表进行查询操作
	 * </p>
	 *
	 * @param sqlSession
	 *            SqlSession对象
	 * @param idList
	 *            数据表ID集合
	 * @return 一般返回List<AbstractBean>对象。
	 */
	public List<T> listById(SqlSession sqlSession, List<Integer> idList) {
		return sqlSession.selectList(baseSqlId + ".listById", idList);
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
	public List<T> listById(List<Integer> idList) throws SQLException {
		SqlSession sqlSession = null;
		try {
			if (idList.size() == 0) {
				return new ArrayList<T>();
			}
			sqlSession = getSqlSessionFactory().openSession();
			return listById(sqlSession, idList);
		} catch (Exception e) {
			logger.error("查询数据失败", e);
			throw new SQLException("查询数据失败");
		} finally {
			if (sqlSession != null) {
				sqlSession.close();
			}
		}
	}

	/**
	 * <p>
	 * 对单表进行统计操作
	 * </p>
	 *
	 * @param sqlSession
	 *            SqlSession对象
	 * @param param
	 *            Map<String, Object>对象
	 * @return 一般返回Map<String, Object>对象。
	 */
	@SuppressWarnings("rawtypes")
	public List listByStatics(SqlSession sqlSession, Map<String, Object> param) {
		return sqlSession.selectList(baseSqlId + ".listByStatics", param);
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
	@SuppressWarnings("rawtypes")
	public List listByStatics(Map<String, Object> param) throws SQLException {
		SqlSession sqlSession = null;
		try {
			sqlSession = getSqlSessionFactory().openSession();
			return listByStatics(sqlSession, param);
		} catch (Exception e) {
			logger.error("统计数据失败", e);
			throw new SQLException("统计数据失败");
		} finally {
			if (sqlSession != null) {
				sqlSession.close();
			}
		}
	}

	/**
	 * <p>
	 * 对单表进行查询操作
	 * </p>
	 *
	 * @param sqlSession
	 *            SqlSession对象
	 * @param sqlId
	 *            MyBatis配置文件中的SQL-ID
	 * @param param
	 *            查询的参数,一般是HashMap<String, Object>对象;<br/>
	 *            但是也有String对象单参数查询。
	 * @return 一般返回List<AbstractBean>对象。
	 */
	@SuppressWarnings("rawtypes")
	protected List list(SqlSession sqlSession, String sqlId, Object param) {
		return sqlSession.selectList(baseSqlId + "." + sqlId, param);
	}

	/**
	 * <p>
	 * 进行查询操作
	 * </p>
	 *
	 * @param sqlId
	 *            MyBatis配置文件中的SQL-ID
	 * @param param
	 *            查询的参数
	 * @return 一般返回List<AbstractBean>对象。
	 */
	@SuppressWarnings("rawtypes")
	protected List list(String sqlId, Object param) throws SQLException {
		SqlSession sqlSession = null;
		try {
			sqlSession = getSqlSessionFactory().openSession();
			return list(sqlSession, sqlId, param);
		} catch (Exception e) {
			logger.error("查询数据失败", e);
			throw new SQLException("查询数据失败");
		} finally {
			if (sqlSession != null) {
				sqlSession.close();
			}
		}
	}

	/**
	 * <p>
	 * 对单表进行查询操作
	 * </p>
	 *
	 * @param sqlSession
	 *            SqlSession对象
	 * @param param
	 *            查询的参数,一般是HashMap<String, Object>对象;<br/>
	 *            但是也有String对象单参数查询。
	 * @return 一般返回List<AbstractBean>对象。
	 */
	public Integer getByTotal(SqlSession sqlSession, Map<String, Object> param) {
		return sqlSession.selectOne(baseSqlId + ".getByTotal", param);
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
	public Integer getByTotal(Map<String, Object> param) throws SQLException {
		SqlSession sqlSession = null;
		try {
			sqlSession = getSqlSessionFactory().openSession();
			return getByTotal(sqlSession, param);
		} catch (Exception e) {
			logger.error("查询数据失败", e);
			throw new SQLException("查询数据失败");
		} finally {
			if (sqlSession != null) {
				sqlSession.close();
			}
		}
	}

	/**
	 * <p>
	 * 对单表进行查询操作
	 * </p>
	 *
	 * @param sqlSession
	 *            SqlSession对象
	 * @param id
	 *            数据表ID
	 * @return 一般返回AbstractBean对象。
	 */
	public T getById(SqlSession sqlSession, Integer id) {
		return sqlSession.selectOne(baseSqlId + ".getById", id);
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
	public T getById(Integer id) throws SQLException {
		SqlSession sqlSession = null;
		try {
			sqlSession = getSqlSessionFactory().openSession();
			return getById(sqlSession, id);
		} catch (Exception e) {
			logger.error("查询数据失败", e);
			throw new SQLException("查询数据失败");
		} finally {
			if (sqlSession != null) {
				sqlSession.close();
			}
		}
	}

	/**
	 * <p>
	 * 对单表进行查询操作
	 * </p>
	 *
	 * @param sqlSession
	 *            SqlSession对象
	 * @param sqlId
	 *            MyBatis配置文件中的SQL-ID
	 * @param param
	 *            查询的参数
	 * @return 一般返回对象。
	 */
	protected Object get(SqlSession sqlSession, String sqlId, Object param) {
		return sqlSession.selectOne(baseSqlId + "." + sqlId, param);
	}

	/**
	 * <p>
	 * 对单表进行查询操作
	 * </p>
	 *
	 * @param sqlId
	 *            MyBatis配置文件中的SQL-ID
	 * @param param
	 *            查询的参数
	 * @return 一般返回对象。
	 */
	protected Object get(String sqlId, Object param) throws SQLException {
		SqlSession sqlSession = null;
		try {
			sqlSession = getSqlSessionFactory().openSession();
			return get(sqlSession, sqlId, param);
		} catch (Exception e) {
			logger.error("查询数据失败", e);
			throw new SQLException("查询数据失败");
		} finally {
			if (sqlSession != null) {
				sqlSession.close();
			}
		}
	}

}
