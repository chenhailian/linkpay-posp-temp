package com.linkpay.framework.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.defaults.DefaultSqlSessionFactory;

import com.linkpay.framework.service.AbstractService;

/**
 * @项目: framework
 * @说明: MyBatis的工具类<br/>
 * @作者: CHAN
 * @时间: 2020-11-20 上午10:02:35
 */
public class MyBatisUtil {

	/**
	 * SqlSession的工厂
	 */
	public static SqlSessionFactory sqlSessionFactory = null;
	/**
	 * SqlSessionFactory的集合
	 */
	private static Map<String, SqlSessionFactory> SQL_SESSION_FACTORY_MAP = new HashMap<String, SqlSessionFactory>();

	/**
	 * 初始化MyBatis配置文件,创建SqlSessionFactory对象
	 */
	static {
		sqlSessionFactory = buildFactory(null);
	}

	/**
	 * 创建SqlSessionFactory对象
	 *
	 * @param environment
	 *            配置信息<br/>
	 *            可以用来构造新的数据源
	 * @return
	 */
	public static SqlSessionFactory buildFactory(String environment) {
		if(SQL_SESSION_FACTORY_MAP.containsKey(environment)){
			return SQL_SESSION_FACTORY_MAP.get(environment);
		}else{
			SqlSessionFactory factory = buildFactoryById(environment);
			SQL_SESSION_FACTORY_MAP.put(environment, factory);
			return factory;
		}
	}

	/**
	 * 根据mybatis配置文件中的environment节点中的id属性获取数据源
	 * @param environment
	 * @return
	 */
	private static SqlSessionFactory buildFactoryById(String environment){
		FileInputStream fis = null;
		InputStreamReader isr = null;
		Log _logger = null;
		try {
			_logger = LogFactory.getLog(AbstractService.class);
			_logger.info("Initializing MyBatis configuration file");

			File file = null;
			String xmlFile = "/org/apache/mybatis/mybatis-config.xml";
			URL url = AbstractService.class.getResource(xmlFile);
			if (url == null) {
				xmlFile = "cfg/mybatis/mybatis-config.xml";
				file = new File(xmlFile);
			} else {
				file = new File(url.getFile());
			}

			/* File file = new File("cfg/mybatis/mybatis-config.xml"); */
			_logger.info("Mybatis Path:" + file.getAbsolutePath());
			if (!file.exists()) {
				throw new Exception("No Mybatis Configuration File");
			}
			fis = new FileInputStream(file);
			isr = new InputStreamReader(fis, StandardCharsets.UTF_8);
			MyBatisConfigBuilder parser = new MyBatisConfigBuilder(isr, environment, new Properties());
			return new DefaultSqlSessionFactory(parser.parse());
		} catch (Exception e) {
			_logger.error("Init MyBatis Exception", e);
			return null;
		} finally {
			try {
				if (isr != null)
					isr.close();
				if (fis != null)
					fis.close();
			} catch (Exception e) {
			}
		}
	}

}
