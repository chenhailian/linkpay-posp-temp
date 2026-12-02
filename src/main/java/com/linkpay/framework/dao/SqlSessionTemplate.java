package com.linkpay.framework.dao;

import org.apache.commons.logging.Log;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;

/**
 * SqlSession 事务模板。
 *
 * <p>
 * 将散落在 {@code AbstractDao} 各方法里的「openSession → 执行 → commit/rollback → close」
 * 样板代码收敛为三个模板方法，消除重复、统一事务边界：
 * <ul>
 * <li>{@link #read(ReadCallback)}：读操作，执行后仅关闭 Session；</li>
 * <li>{@link #write(WriteCallback)}：写操作，执行后提交，异常回滚；</li>
 * <li>{@link #write(WriteCallback)} 的返回结果类型由回调决定。</li>
 * </ul>
 * </p>
 *
 * <p>
 * 回调接口：
 * {@link ReadCallback} 与 {@link WriteCallback} 均以 {@link SqlSession} 为入参，
 * 使「带 Session 的多表事务」仍能复用同一套模板。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public class SqlSessionTemplate {

	/** 日志对象 */
	private final Log logger;

	public SqlSessionTemplate(Log logger) {
		this.logger = logger;
	}

	/**
	 * 读操作回调。
	 *
	 * @param <T> 返回类型
	 */
	public interface ReadCallback<T> {
		T doInSession(SqlSession sqlSession) throws Exception;
	}

	/**
	 * 写操作回调。
	 *
	 * @param <T> 返回类型
	 */
	public interface WriteCallback<T> {
		T doInSession(SqlSession sqlSession) throws Exception;
	}

	/**
	 * 执行读操作：openSession → 执行 → close。
	 *
	 * @param factory SqlSessionFactory
	 * @param callback 回调
	 * @param errorMessage 异常说明
	 * @param <T> 返回类型
	 * @return 查询结果
	 * @throws java.sql.SQLException 执行失败
	 */
	public <T> T read(SqlSessionFactory factory, ReadCallback<T> callback, String errorMessage) throws java.sql.SQLException {
		SqlSession sqlSession = null;
		try {
			sqlSession = factory.openSession();
			return callback.doInSession(sqlSession);
		} catch (Exception e) {
			logger.error(errorMessage, e);
			throw new java.sql.SQLException(errorMessage);
		} finally {
			if (sqlSession != null) {
				sqlSession.close();
			}
		}
	}

	/**
	 * 执行写操作：openSession → 执行 → commit（异常 rollback）→ close。
	 *
	 * @param factory SqlSessionFactory
	 * @param callback 回调
	 * @param errorMessage 异常说明
	 * @param <T> 返回类型
	 * @return 执行结果
	 * @throws java.sql.SQLException 执行失败
	 */
	public <T> T write(SqlSessionFactory factory, WriteCallback<T> callback, String errorMessage) throws java.sql.SQLException {
		SqlSession sqlSession = null;
		try {
			sqlSession = factory.openSession();
			T result = callback.doInSession(sqlSession);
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
			logger.error(errorMessage, e);
			throw new java.sql.SQLException(errorMessage);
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
}
