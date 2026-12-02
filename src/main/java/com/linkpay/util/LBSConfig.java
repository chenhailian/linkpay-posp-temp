package com.linkpay.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * LBS基站定位服务配置加载器
 * 从lbs.properties文件加载配置参数
 *
 * @project linkpay-posp
 * @author Richard CHAN
 * @date 2026-1-5
 */
public class LBSConfig {

	/**
	 * 日志对象
	 */
	private static Log logger = LogFactory.getLog(LBSConfig.class);

	/**
	 * 配置对象
	 */
	private static Properties properties = new Properties();

	/**
	 * 配置文件路径
	 */
	private static final String CONFIG_FILE = "lbs.properties";

	// 静态初始化块，加载配置文件
	static {
		InputStream in = null;
		try {
			in = LBSConfig.class.getClassLoader().getResourceAsStream(CONFIG_FILE);
			if (in == null) {
				logger.error("LBS Configuration File: " + CONFIG_FILE);
			} else {
				properties.load(in);
				logger.info("Load LBS Configuration File Success: " + CONFIG_FILE);
			}
		} catch (IOException e) {
			logger.error("Load LBS Configuration File: " + CONFIG_FILE, e);
		} finally {
			if (in != null) {
				try {
					in.close();
				} catch (IOException e) {
					logger.error("Close LBS File Error", e);
				}
			}
		}
	}

	// ============================================
	// Caffeine缓存配置
	// ============================================

	/**
	 * 获取最大缓存数量
	 * 默认值：150000（15万个基站）
	 */
	public static int getCacheMaximumSize() {
		return getIntProperty("lbs.cache.maximumSize", 150000);
	}

	/**
	 * 获取缓存过期天数
	 * 默认值：30天
	 */
	public static int getCacheExpireDays() {
		return getIntProperty("lbs.cache.expireDays", 30);
	}

	/**
	 * 是否开启缓存统计
	 * 默认值：true
	 */
	public static boolean isCacheRecordStats() {
		return getBooleanProperty("lbs.cache.recordStats", true);
	}

	// ============================================
	// API接口配置
	// ============================================


	public static boolean chkLBSEnable(){
		return getBooleanProperty("lbs.enable", false);
	}

	/**
	 * 获取基站渠道
	 * 默认值：cellocation
	 */
	public static String getChannel() {
		return getProperty("lbs.api.channel", "cellocation");
	}


	/**
	 * 获取中国基站定位API URL
	 * 默认值：http://api.cellocation.com:84/cell/
	 */
	public static String getChinaApiUrl() {
		return getProperty("lbs.api.china.url", "http://api.cellocation.com:84/cell/");
	}

	/**
	 * 获取国际基站定位API URL（包括印尼）
	 * 默认值：http://api.cellocation.com:84/global/
	 */
	public static String getGlobalApiUrl() {
		return getProperty("lbs.api.global.url", "http://api.cellocation.com:84/global/");
	}

	/**
	 * 获取API响应格式
	 * 默认值：csv
	 */
	public static String getApiOutput() {
		return getProperty("lbs.api.output", "csv");
	}

	// ============================================
	// 备用API配置（可选）
	// ============================================

	/**
	 * 获取备用API URL
	 */
	public static String getOpencellApiUrl() {
		return getProperty("lbs.api.opencellid.url", null);
	}

	/**
	 * 获取备用API密钥
	 */
	public static String getOpencellApiKey() {
		return getProperty("lbs.api.opencellid.key", null);
	}

	/**
	 * 获取备用API响应格式
	 */
	public static String getOpencellApiFormat() {
		return getProperty("lbs.api.opencellid.format", "json");
	}

	/**
	 * 获取 Google Geolocation API URL
	 */
	public static String getGoogleGeolocationUrl() {
		return getProperty("lbs.api.google.geolocation.url", "https://www.googleapis.com/geolocation/v1/geolocate");
	}

	/**
	 * 获取 Google Geolocation API Key
	 */
	public static String getGoogleGeolocationKey() {
		return getProperty("lbs.api.google.geolocation.key", null);
	}

	// ============================================
	// 反向地理编码配置
	// ============================================

	/**
	 * 获取反向地理编码服务类型
	 * 默认值：nominatim
	 */
	public static String getGeocodeService() {
		return getProperty("lbs.geocode.service", "nominatim");
	}

	/**
	 * 获取 Nominatim API URL
	 * 默认值：https://nominatim.openstreetmap.org/reverse
	 */
	public static String getNominatimUrl() {
		return getProperty("lbs.geocode.nominatim.url", "https://nominatim.openstreetmap.org/reverse");
	}

	/**
	 * 获取 Google Maps Geocoding API URL
	 * 默认值：https://maps.googleapis.com/maps/api/geocode/json
	 */
	public static String getGoogleGeocodeUrl() {
		return getProperty("lbs.geocode.google.url", "https://maps.googleapis.com/maps/api/geocode/json");
	}

	/**
	 * 获取 Google Maps API Key
	 */
	public static String getGoogleApiKey() {
		return getProperty("lbs.geocode.google.key", null);
	}

	// ============================================
	// 私有工具方法
	// ============================================

	/**
	 * 获取字符串类型的配置值
	 */
	private static String getProperty(String key, String defaultValue) {
		String value = properties.getProperty(key);
		if (value == null || value.trim().isEmpty()) {
			return defaultValue;
		}
		return value.trim();
	}

	/**
	 * 获取整数类型的配置值
	 */
	private static int getIntProperty(String key, int defaultValue) {
		String value = properties.getProperty(key);
		if (value == null || value.trim().isEmpty()) {
			return defaultValue;
		}
		try {
			return Integer.parseInt(value.trim());
		} catch (NumberFormatException e) {
			logger.error("配置项[" + key + "]值[" + value + "]不是有效的整数，使用默认值: " + defaultValue);
			return defaultValue;
		}
	}

	/**
	 * 获取布尔类型的配置值
	 */
	private static boolean getBooleanProperty(String key, boolean defaultValue) {
		String value = properties.getProperty(key);
		if (value == null || value.trim().isEmpty()) {
			return defaultValue;
		}
		return Boolean.parseBoolean(value.trim());
	}

	/**
	 * 打印所有配置信息（用于调试）
	 */
	public static String printConfig() {
		StringBuilder sb = new StringBuilder();
		sb.append("\n========== LBS配置信息 ==========\n");
		sb.append("缓存最大数量: ").append(getCacheMaximumSize()).append("\n");
		sb.append("缓存过期天数: ").append(getCacheExpireDays()).append("天\n");
		sb.append("缓存统计开关: ").append(isCacheRecordStats()).append("\n");
		sb.append("中国API地址: ").append(getChinaApiUrl()).append("\n");
		sb.append("国际API地址: ").append(getGlobalApiUrl()).append("\n");
		sb.append("API输出格式: ").append(getApiOutput()).append("\n");
		sb.append("反向编码服务: ").append(getGeocodeService()).append("\n");
		if ("nominatim".equalsIgnoreCase(getGeocodeService())) {
			sb.append("Nominatim URL: ").append(getNominatimUrl()).append("\n");
		} else if ("google".equalsIgnoreCase(getGeocodeService())) {
			sb.append("Google API URL: ").append(getGoogleGeocodeUrl()).append("\n");
			sb.append("Google API Key: ").append(getGoogleApiKey() != null ? "*****" : "未配置").append("\n");
		}
		sb.append("=================================\n");
		return sb.toString();
	}
}
