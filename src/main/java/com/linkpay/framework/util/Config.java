package com.linkpay.framework.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.util.Properties;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.linkpay.framework.file.DynamicConfig;

/**
 * @项目: framework
 * @说明: 配置文件的工具类<br/>
 * @作者: CHAN
 * @时间: 2020-6-17 下午9:28:27
 */
public class Config implements DynamicConfig {

	/**
	 * 单例模式
	 */
	private static Config cfg = null;
	/**
	 * 配置文件路径
	 */
	private static String path = null;
	/**
	 * 配置文件内的参数信息
	 */
	private static Properties prop = new Properties();
	/**
	 * 日志记录信息
	 */
	protected static Log logger = LogFactory.getLog(Config.class);

	/**
	 * 项目启动的时候加载配置文件
	 */
	static {
		Config cfg = Config.newInstance();
		cfg.reload();
		/*if(JDKUtil.getClassVersion() >= 51){
			File file = new File(cfg.path);
			try {
				JDK7Watch watch = JDK7Watch.newInstance();
				watch.monitor(file.getParent(), file.getName(), cfg);
			} catch (Exception e) {
				logger.error("文件监控启动失败", e);
			}
		}else{
			logger.warn("JDK版本低于1.7，无法自动加载conf.xml配置文件");
		}*/
	}

	/**
	 * 构造方法
	 */
	private Config() {
	}

	public static Config newInstance() {
		if (cfg == null) {
			cfg = new Config();
		}
		return cfg;
	}

	/**
	 * 判断参数是否已经配置
	 *
	 * @param key
	 *            参数名
	 * @return
	 */
	public static boolean containsKey(String key) {
		return prop.containsKey(key);
	}

	/**
	 * 获取字符串格式的数据
	 *
	 * @param key
	 *            参数名
	 * @return
	 */
	public static String getString(String key) {
		return prop.getProperty(key);
	}

	/**
	 * 获取字符串格式的数据
	 *
	 * @param key
	 *            参数名
	 * @param defaultValue
	 *            默认值
	 * @return
	 */
	public static String getString(String key, String defaultValue) {
		if (prop.containsKey(key)) {
			return prop.getProperty(key);
		} else {
			return defaultValue;
		}
	}

	/**
	 * 获取布尔值的数据
	 *
	 * @param key
	 *            参数名
	 * @return
	 */
	public static boolean getBoolean(String key) {
		return Boolean.parseBoolean(prop.getProperty(key));
	}

	/**
	 * 获取布尔值的数据
	 *
	 * @param key
	 *            参数名
	 * @param defaultValue
	 *            默认值
	 * @return
	 */
	public static boolean getBoolean(String key, boolean defaultValue) {
		if (prop.containsKey(key)) {
			String value = prop.getProperty(key);
			if (value.equalsIgnoreCase("true") || value.equalsIgnoreCase("false")) {
				return Boolean.parseBoolean(value);
			} else {
				return defaultValue;
			}
		} else {
			return defaultValue;
		}
	}

	/**
	 * 获取数值类型的数据
	 *
	 * @param key
	 *            参数名
	 * @return
	 */
	public static int getInt(String key) {
		return Integer.parseInt(prop.getProperty(key));
	}

	/**
	 * 获取数值类型的数据
	 *
	 * @param key
	 *            参数名
	 * @param defaultValue
	 *            默认值
	 * @return
	 */
	public static int getInt(String key, int defaultValue) {
		if (prop.containsKey(key)) {
			String value = prop.getProperty(key);
			if (StrUtil.isInteger(value)) {
				return Integer.parseInt(value);
			} else {
				return defaultValue;
			}
		} else {
			return defaultValue;
		}
	}

	/**
	 * 获取数值类型的数据
	 *
	 * @param key
	 *            参数名
	 * @return
	 */
	public static long getLong(String key) {
		return Long.parseLong(prop.getProperty(key));
	}

	/**
	 * 获取数值类型的数据
	 *
	 * @param key
	 *            参数名
	 * @param defaultValue
	 *            默认值
	 * @return
	 */
	public static long getLong(String key, long defaultValue) {
		if (prop.containsKey(key)) {
			String value = prop.getProperty(key);
			if (StrUtil.isInteger(value)) {
				return Long.parseLong(value);
			} else {
				return defaultValue;
			}
		} else {
			return defaultValue;
		}
	}

	/**
	 * 获取字符串格式的数据
	 *
	 * @param key
	 *            参数名
	 * @return
	 */
	public static BigDecimal getDecimal(String key) {
		return new BigDecimal(prop.getProperty(key));
	}

	/**
	 * 获取字符串格式的数据
	 *
	 * @param key
	 *            参数名
	 * @param defaultValue
	 *            默认值
	 * @return
	 */
	public static BigDecimal getDecimal(String key, BigDecimal defaultValue) {
		if (prop.containsKey(key)) {
			String value = prop.getProperty(key);
			if (StrUtil.isBigDecimal(value)) {
				return new BigDecimal(value);
			} else {
				return defaultValue;
			}
		} else {
			return defaultValue;
		}
	}

	/**
	 * 加载配置文件<br/>
	 * 项目启动的时候会加载，也可以动态的加载配置文件
	 *
	 * @return
	 */
	public boolean reload() {
		ClassLoader loader = Config.class.getClassLoader();
		URL url = loader.getResource("conf.xml");
		if (url == null) {
			path = "cfg/conf.xml";
			if (new File(path).exists()) {
				return reload(path);
			} else {
				path = "cfg/cfg/conf.xml";
				if (new File(path).exists()) {
					return reload(path);
				} else {
					logger.error("找不到配置文件conf.xml");
					return false;
				}
			}
		} else {
			path = url.getPath();
			return reload(path);
		}
	}
    //	   Merch Pool Configuration
	public static boolean chkIfServiceFeeEnable(){
		return getBoolean("service.fee.enable", false);
	}
	public static boolean chkIfMerchPoolEnable(){
		return getBoolean("merch.pool.enable", false);
	}

	public static int getDailyTxnMaxHitPerCard(){
		return getInt("merch.pool.daily.txn.max.hit.per.card", 5);
	}

	public static int getMonthlyTxnMaxHitPerCard(){
		return getInt("merch.pool.monthly.txn.max.hit.per.card", 10);
	}

	/**
	 * 是否启用商户池跨卡号频率控制
	 */
	public static boolean isMerchPoolFrequencyControlEnabled(){
		return getBoolean("merch.pool.frequency.control.enable", false);
	}

	/**
	 * 获取频率控制缓存模式: local-本地缓存, redis-Redis缓存
	 */
	public static String getMerchPoolFrequencyCacheMode(){
		return getString("merch.pool.frequency.cache.mode", "local");
	}

	/**
	 * 获取Redis主机地址
	 */
	public static String getMerchPoolFrequencyRedisHost(){
		return getString("merch.pool.frequency.redis.host", "127.0.0.1");
	}

	/**
	 * 获取Redis端口
	 */
	public static int getMerchPoolFrequencyRedisPort(){
		return getInt("merch.pool.frequency.redis.port", 6379);
	}

	/**
	 * 获取Redis密码
	 */
	public static String getMerchPoolFrequencyRedisPassword(){
		return getString("merch.pool.frequency.redis.password", "");
	}

	/**
	 * 获取Redis数据库索引
	 */
	public static int getMerchPoolFrequencyRedisDatabase(){
		return getInt("merch.pool.frequency.redis.database", 0);
	}

	/**
	 * 获取Redis超时时间(毫秒)
	 */
	public static int getMerchPoolFrequencyRedisTimeout(){
		return getInt("merch.pool.frequency.redis.timeout", 3000);
	}

	/**
	 * 获取权重计算时间窗口(秒)
	 */
	public static int getMerchPoolFrequencyWeightWindowSec(){
		return getInt("merch.pool.frequency.weight.window.sec", 1800);
	}

	/**
	 * 获取权重最大值
	 */
	public static int getMerchPoolFrequencyWeightMax(){
		return getInt("merch.pool.frequency.weight.max", 100);
	}

	/**
	 * 加载配置文件<br/>
	 * 项目启动的时候会加载，也可以动态的加载配置文件
	 *
	 * @param path
	 *            配置文件路径
	 * @return
	 */
	public boolean reload(String path) {
		FileInputStream fis = null;
		try {
			System.out.println("Load System Config File:" + path);
			File file = new File(path);
			fis = new FileInputStream(file);
			if (prop == null) {
				prop = new Properties();
			}
			prop.loadFromXML(fis);
			return true;
		} catch (Exception e) {
			System.out.println("Init Config File Error: " + e.getMessage());
			return false;
		} finally {
			if (fis != null) {
				try {
					fis.close();
				} catch (IOException e) {
				}
			}
		}
	}
}
