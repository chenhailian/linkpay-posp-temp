package com.linkpay.framework.util;

import java.sql.Statement;
import java.util.Properties;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Plugin;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.session.ResultHandler;

/**
 * @项目: framework
 * @说明: 慢查询监控<br/>
 *      配置说明:<br/>
 *      1.log4j.xml中配置sqlLog日志<br/>
 *      2.mybatis-config.xml中配置插件<br/>
 * @作者: CHAN
 * @时间: 2020-11-24 下午6:31:54
 */
@Intercepts({ @Signature(type = StatementHandler.class, method = "query", args = { Statement.class, ResultHandler.class }), @Signature(type = StatementHandler.class, method = "update", args = { Statement.class }),
		@Signature(type = StatementHandler.class, method = "batch", args = { Statement.class }) })
public class MybatisInterceptor implements Interceptor {

	/**
	 * 超时时间
	 */
	private int timeout;
	/**
	 * 日志对象
	 */
	private Log logger = LogFactory.getLog("sqlLog");

	@Override
	public Object intercept(Invocation invocation) throws Throwable {
		long startTime = System.currentTimeMillis();
		try {
			return invocation.proceed();
		} finally {
			long endTime = System.currentTimeMillis();
			long time = endTime - startTime;
			if (time >= timeout) {
				StatementHandler statementHandler = (StatementHandler) invocation.getTarget();
				BoundSql boundSql = statementHandler.getBoundSql();
				String sql = boundSql.getSql();
				sql = sql.replaceAll("\n", "").replaceAll("\\s+", " ");
				logger.warn("[" + time + "]" + sql);
			}
		}
	}

	@Override
	public Object plugin(Object target) {
		return Plugin.wrap(target, this);
	}

	@Override
	public void setProperties(Properties prop) {
		this.timeout = Integer.parseInt(prop.getProperty("timeout"));
	}

}
