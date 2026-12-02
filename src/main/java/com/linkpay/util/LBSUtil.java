package com.linkpay.util;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.linkpay.framework.http.YzyuePost;
import com.linkpay.framework.util.StrUtil;

/**
 * 基站定位的工具类
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2025-9-9 下午7:32:18
 */
public class LBSUtil {

	/**
	 * 日志对象
	 */
	private static Log logger = LogFactory.getLog(LBSUtil.class);

	/**
	 * LBS定位缓存（印尼场景优化）
	 * - 最大缓存150000个基站位置信息（印尼全国约20-30万基站，预留充足空间）
	 * - 30天后自动过期（印尼基站位置变化较少，延长缓存时间减少API调用）
	 * - 线程安全
	 * - 支持LRU淘汰策略
	 * - 预估内存占用：约30MB
	 */
	private static final Cache<String, String> LBS_CACHE = Caffeine.newBuilder()
		.maximumSize(80000)  // 最大缓存15万个基站（印尼场景优化）
		.expireAfterWrite(20, TimeUnit.DAYS)  // 30天后过期（印尼基站变化少）
		.recordStats()  // 记录统计信息（命中率等）
		.build();

	/**
	 * 查询定位信息
	 *
	 * @param field62 62域的信息
	 * @return
	 */
	public static String query(String field62) {

		if(!LBSConfig.chkLBSEnable()){
			logger.info("LBS Disabled");
			return field62;
		}


		try {
			/** 解析基站信息并构造缓存Key **/
			String[] lbs = field62.split("\\|");
			String key = lbs[0] + lbs[1] + lbs[2] + lbs[3];



			/** 判断缓存中是否已经存在 **/
			String cached = LBS_CACHE.getIfPresent(key);
			if (cached != null) {
				if (logger.isDebugEnabled()) {
					logger.debug("LBS Cache Hitted，key=" + key + ", value=" + cached);
				}
				return field62 + "," + cached;
			}

			if (logger.isDebugEnabled()) {
				logger.debug("LBS Cache not hit, Start Query By API，key=" + key);
			}

			/** 构造请求的URL信息（从配置文件读取） **/
			StringBuffer sb = new StringBuffer();
			if("460".equals(lbs[0])){
				// 中国基站定位API
				sb.append(LBSConfig.getChinaApiUrl());
				sb.append("?");
				sb.append("mcc=");
				sb.append(lbs[0]);
				sb.append("&mnc=");// 网络类型：0移动，1联通(电信对应sid)
				if ("01".equals(lbs[1])) {// 中国联通
					sb.append("1");
				} else {// 中国移动
					sb.append("0");
				}
				sb.append("&lac=");
				sb.append(lbs[2]);
				sb.append("&ci=");
				sb.append(lbs[3]);
				sb.append("&output=");
				sb.append(LBSConfig.getApiOutput());
			} else if("510".equals(lbs[0])){
				// 国际基站定位API（包括印尼）
				String channel = LBSConfig.getChannel();

				if("cellocation".equalsIgnoreCase(channel)){
					sb.append(LBSConfig.getGlobalApiUrl());
					sb.append("?");
					sb.append("mcc="); // 中国460，印尼510
					sb.append(lbs[0]);
					sb.append("&mnc=");
					sb.append(lbs[1]);
					sb.append("&lac=");
					sb.append(lbs[2]);
					sb.append("&ci=");
					sb.append(lbs[3]);
					sb.append("&output=");
					sb.append(LBSConfig.getApiOutput());
				} else if("OpenCellID".equalsIgnoreCase(channel)){
					// 使用 OpenCellID 服务
					sb.append(LBSConfig.getOpencellApiUrl());
					sb.append("?");
					sb.append("key=");
					sb.append(LBSConfig.getOpencellApiKey());
					sb.append("&mcc="); // 中国460，印尼510
					sb.append(lbs[0]);
					sb.append("&mnc=");
					sb.append(lbs[1]);
					sb.append("&lac=");
					sb.append(lbs[2]);
					sb.append("&cellid=");
					sb.append(lbs[3]);
					sb.append("&format=");
					sb.append(LBSConfig.getOpencellApiFormat());
				} else if("google".equalsIgnoreCase(channel)){
					// 使用 Google Geolocation API - 需要 POST 请求
					// 这里仅构造 URL，POST 请求体后面构造
					String apiKey = LBSConfig.getGoogleGeolocationKey();
					if (StrUtil.isEmpty(apiKey) || "YOUR_GOOGLE_API_KEY_HERE".equals(apiKey)) {
						logger.error("Google Geolocation API Key 未配置");
						return field62;
					}
					sb.append(LBSConfig.getGoogleGeolocationUrl());
					sb.append("?key=");
					sb.append(apiKey);
				}

				if (logger.isDebugEnabled()) {
					logger.debug("LBS请求URL: " + sb.toString());
				}
			}else{
				logger.warn("Current LBS Channel Not Supported, Return Original Data");
				return field62;
			}

			/** 获取定位信息 **/
			String response = null;
			String channel = LBSConfig.getChannel();

			if ("510".equals(lbs[0]) && "google".equalsIgnoreCase(channel)) {
				// Google Geolocation API 需要 POST 请求，发送 JSON 格式请求体
				String requestBody = buildGoogleGeolocationRequest(lbs[0], lbs[1], lbs[2], lbs[3]);
				// 设置 JSON 请求头
				Map<String, String> headers = new HashMap<>();
				headers.put("Content-Type", "application/json");
				response = YzyuePost.receiveBySend(logger, sb.toString(), headers, requestBody, StandardCharsets.UTF_8);
			} else {
				// 其他 API 使用 GET 请求
				response = YzyuePost.receiveBySend(logger, sb.toString(), null, StandardCharsets.UTF_8);
			}

			if (StrUtil.isEmpty(response)) {
				logger.error("定位响应为空");
				return field62;
			}

			if (logger.isDebugEnabled()) {
				logger.debug("LBS API响应: " + response);
			}

			/** 根据不同API渠道解析响应 **/
			String location = null;

			if ("510".equals(lbs[0]) && "OpenCellID".equalsIgnoreCase(channel)) {
				// OpenCellID API - JSON格式响应
				location = parseOpenCellIDResponse(response);
			} else if ("510".equals(lbs[0]) && "google".equalsIgnoreCase(channel)) {
				// Google Geolocation API - JSON格式响应
				location = parseGoogleGeolocationResponse(response);
			} else {
				// cellocation API - CSV格式响应
				location = parseCellocationResponse(response);
			}

			if (StrUtil.isEmpty(location)) {
				logger.warn("Can Not Parse Location Information, Return Original Data");
				return field62;
			} else {
				/** 放入缓存 **/
				LBS_CACHE.put(key, location);
				if (logger.isDebugEnabled()) {
					logger.debug("LBS Query Success From Cache，key=" + key + ", value=" + location);
				}
				return field62 + "," + location;
			}
		} catch (Exception e) {
			logger.error("Location Failed.", e);
			e.printStackTrace();
			return field62;
		}
	}

	/**
	 * 解析cellocation API的CSV格式响应
	 * 响应格式：0,经度,纬度,精度,"地址信息;其他信息"
	 *
	 * @param response API响应字符串
	 * @return 地址信息，解析失败返回null
	 */
	private static String parseCellocationResponse(String response) {
		try {
			if (!response.startsWith("0,")) {
				logger.error("cellocation API Response Exception: " + response);
				return null;
			}
			String[] info = response.split(",");
			if (info.length < 5) {
				logger.error("cellocation API Response Format Exception: " + response);
				return null;
			}
			String location = info[4].replaceAll("\"", "");
			String result = location.split(";")[0];
			return result;
		} catch (Exception e) {
			logger.error("Parse Cellocation Exception: " + response, e);
			return null;
		}
	}

	/**
	 * 解析OpenCellID API的JSON格式响应
	 * 响应格式：{"status":"ok","lat":xxx,"lon":xxx,"accuracy":xxx,...}
	 * 或错误响应：{"error":"..."}
	 *
	 * @param response API响应字符串
	 * @return 地址信息（经纬度格式），解析失败返回null
	 */
	private static String parseOpenCellIDResponse(String response) {
		try {
			// 检查是否包含错误
			if (response.contains("\"error\"")) {
				logger.error("OpenCellID API返回错误: " + response);
				return null;
			}

			// 简单的JSON解析（避免引入额外依赖）
			String lat = extractJsonValue(response, "lat");
			String lon = extractJsonValue(response, "lon");

			if (StrUtil.isEmpty(lat) || StrUtil.isEmpty(lon)) {
				logger.error("OpenCellID API响应缺少经纬度信息: " + response);
				return null;
			}

			// 进行反向地理编码，将经纬度转换为地址
			String address = reverseGeocode(lat, lon);

			if (!StrUtil.isEmpty(address)) {
				// 成功获取地址，返回地址信息
				return address;
			} else {
				// 反向地理编码失败，返回经纬度信息
				logger.warn("反向地理编码失败，返回经纬度: Lat=" + lat + ", Lon=" + lon);
				return "Lat: " + lat + ", Lon: " + lon;
			}
		} catch (Exception e) {
			logger.error("解析OpenCellID响应失败: " + response, e);
			return null;
		}
	}

	/**
	 * 从JSON字符串中提取指定字段的值
	 *
	 * @param json JSON字符串
	 * @param key 字段名
	 * @return 字段值，未找到返回null
	 */
	private static String extractJsonValue(String json, String key) {
		try {
			String pattern = "\"" + key + "\":";
			int startIndex = json.indexOf(pattern);
			if (startIndex == -1) {
				return null;
			}
			startIndex += pattern.length();

			// 跳过可能的空格和引号
			while (startIndex < json.length() && (json.charAt(startIndex) == ' ' || json.charAt(startIndex) == '"')) {
				startIndex++;
			}

			// 查找值的结束位置
			int endIndex = startIndex;
			while (endIndex < json.length()) {
				char c = json.charAt(endIndex);
				if (c == ',' || c == '}' || c == '"') {
					break;
				}
				endIndex++;
			}

			return json.substring(startIndex, endIndex).trim();
		} catch (Exception e) {
			return null;
		}
	}

	/**
	 * 构建 Google Geolocation API 的请求体
	 * 请求格式：{"cellTowers": [{"mobileCountryCode": xxx, "mobileNetworkCode": xxx, "locationAreaCode": xxx, "cellId": xxx}]}
	 *
	 * @param mcc 移动国家码
	 * @param mnc 移动网络码
	 * @param lac 位置区域码
	 * @param cellId 基站ID
	 * @return JSON格式的请求体
	 */
	private static String buildGoogleGeolocationRequest(String mcc, String mnc, String lac, String cellId) {
		StringBuilder json = new StringBuilder();
		json.append("{");
		json.append("\"cellTowers\":[{");
		json.append("\"mobileCountryCode\":").append(mcc).append(",");
		json.append("\"mobileNetworkCode\":").append(mnc).append(",");
		json.append("\"locationAreaCode\":").append(lac).append(",");
		json.append("\"cellId\":").append(cellId);
		json.append("}]");
		json.append("}");
		return json.toString();
	}

	/**
	 * 解析 Google Geolocation API 的 JSON 格式响应
	 * 响应格式：{"location": {"lat": xxx, "lng": xxx}, "accuracy": xxx}
	 * 或错误响应：{"error": {...}}
	 *
	 * @param response API响应字符串
	 * @return 地址信息，解析失败返回null
	 */
	private static String parseGoogleGeolocationResponse(String response) {
		try {
			// 检查是否包含错误
			if (response.contains("\"error\"")) {
				logger.error("Google Geolocation API返回错误: " + response);
				return null;
			}

			// 查找 location 对象
			int locationStart = response.indexOf("\"location\":");
			if (locationStart == -1) {
				logger.error("Google Geolocation API响应中未找到 location 字段: " + response);
				return null;
			}

			// 提取 location 对象中的 lat 和 lng
			String locationJson = response.substring(locationStart);
			String lat = extractJsonValue(locationJson, "lat");
			String lng = extractJsonValue(locationJson, "lng");

			if (StrUtil.isEmpty(lat) || StrUtil.isEmpty(lng)) {
				logger.error("Google Geolocation API响应缺少经纬度信息: " + response);
				return null;
			}

			// 进行反向地理编码，将经纬度转换为地址
			String address = reverseGeocode(lat, lng);

			if (!StrUtil.isEmpty(address)) {
				// 成功获取地址，返回地址信息
				return address;
			} else {
				// 反向地理编码失败，返回经纬度信息
				logger.warn("反向地理编码失败，返回经纬度: Lat=" + lat + ", Lng=" + lng);
				return "Lat: " + lat + ", Lng: " + lng;
			}
		} catch (Exception e) {
			logger.error("解析Google Geolocation响应失败: " + response, e);
			return null;
		}
	}

	/**
	 * 反向地理编码：将经纬度转换为地址
	 * 根据配置选择使用 Nominatim 或 Google Maps API
	 *
	 * @param lat 纬度
	 * @param lon 经度
	 * @return 地址信息，失败返回null
	 */
	private static String reverseGeocode(String lat, String lon) {
		String service = LBSConfig.getGeocodeService();

		if ("google".equalsIgnoreCase(service)) {
			return reverseGeocodeGoogle(lat, lon);
		} else {
			// 默认使用 Nominatim
			return reverseGeocodeNominatim(lat, lon);
		}
	}

	/**
	 * 使用 Nominatim (OpenStreetMap) 进行反向地理编码
	 * 免费服务，无需 API Key
	 *
	 * @param lat 纬度
	 * @param lon 经度
	 * @return 地址信息，失败返回null
	 */
	private static String reverseGeocodeNominatim(String lat, String lon) {
		try {
			// 构建 Nominatim 反向地理编码 API URL
			String url = String.format(
				"%s?format=json&lat=%s&lon=%s&zoom=18&addressdetails=1",
				LBSConfig.getNominatimUrl(), lat, lon
			);

			if (logger.isDebugEnabled()) {
				logger.debug("Nominatim 反向地理编码请求URL: " + url);
			}

			// 调用反向地理编码 API
			String response = YzyuePost.receiveBySend(logger, url, null, StandardCharsets.UTF_8);

			if (StrUtil.isEmpty(response)) {
				logger.warn("Nominatim API响应为空");
				return null;
			}

			if (logger.isDebugEnabled()) {
				logger.debug("Nominatim API响应: " + response);
			}

			// 检查是否有错误
			if (response.contains("\"error\"")) {
				logger.warn("Nominatim API返回错误: " + response);
				return null;
			}

			// 解析 display_name 字段（完整地址）
			String displayName = extractJsonValue(response, "display_name");
			if (!StrUtil.isEmpty(displayName)) {
				return displayName;
			}

			// 如果 display_name 为空，尝试拼接 address 字段
			String country = extractJsonValue(response, "country");
			String state = extractJsonValue(response, "state");
			String city = extractJsonValue(response, "city");
			String town = extractJsonValue(response, "town");
			String village = extractJsonValue(response, "village");

			StringBuilder address = new StringBuilder();
			if (!StrUtil.isEmpty(country)) address.append(country);
			if (!StrUtil.isEmpty(state)) {
				if (address.length() > 0) address.append(", ");
				address.append(state);
			}
			if (!StrUtil.isEmpty(city)) {
				if (address.length() > 0) address.append(", ");
				address.append(city);
			}
			if (!StrUtil.isEmpty(town)) {
				if (address.length() > 0) address.append(", ");
				address.append(town);
			}
			if (!StrUtil.isEmpty(village)) {
				if (address.length() > 0) address.append(", ");
				address.append(village);
			}

			if (address.length() > 0) {
				return address.toString();
			}

			logger.warn("无法从 Nominatim 响应中提取地址信息");
			return null;

		} catch (Exception e) {
			logger.error("Nominatim 反向地理编码失败", e);
			return null;
		}
	}

	/**
	 * 使用 Google Maps Geocoding API 进行反向地理编码
	 * 需要 Google API Key
	 *
	 * @param lat 纬度
	 * @param lon 经度
	 * @return 地址信息，失败返回null
	 */
	private static String reverseGeocodeGoogle(String lat, String lon) {
		try {
			String apiKey = LBSConfig.getGoogleApiKey();
			if (StrUtil.isEmpty(apiKey) || "YOUR_GOOGLE_API_KEY_HERE".equals(apiKey)) {
				logger.error("Google API Key 未配置，无法进行反向地理编码");
				return null;
			}

			// 构建 Google Maps Geocoding API URL
			String url = String.format(
				"%s?latlng=%s,%s&key=%s&language=en",
				LBSConfig.getGoogleGeocodeUrl(), lat, lon, apiKey
			);

			if (logger.isDebugEnabled()) {
				logger.debug("Google Maps 反向地理编码请求URL: " + url.replace(apiKey, "*****"));
			}

			// 调用 Google API
			String response = YzyuePost.receiveBySend(logger, url, null, StandardCharsets.UTF_8);

			if (StrUtil.isEmpty(response)) {
				logger.warn("Google API响应为空");
				return null;
			}

			if (logger.isDebugEnabled()) {
				logger.debug("Google API响应: " + response);
			}

			// 检查状态
			String status = extractJsonValue(response, "status");
			if (!"OK".equals(status)) {
				logger.warn("Google API返回错误状态: " + status);
				return null;
			}

			// 解析 results 数组中的第一个结果
			// Google 响应格式：{"results": [{"formatted_address": "..."}], "status": "OK"}
			int resultsStart = response.indexOf("\"results\":");
			if (resultsStart == -1) {
				logger.warn("Google API响应中未找到 results 字段");
				return null;
			}

			// 查找第一个 formatted_address
			int addressStart = response.indexOf("\"formatted_address\"", resultsStart);
			if (addressStart == -1) {
				logger.warn("Google API响应中未找到 formatted_address 字段");
				return null;
			}

			// 提取 formatted_address 的值
			String formattedAddress = extractJsonValue(response.substring(addressStart), "formatted_address");
			if (!StrUtil.isEmpty(formattedAddress)) {
				return formattedAddress;
			}

			logger.warn("无法从 Google API 响应中提取地址信息");
			return null;

		} catch (Exception e) {
			logger.error("Google 反向地理编码失败", e);
			return null;
		}
	}

	/**
	 * 获取缓存统计信息（用于监控）
	 *
	 * @return 缓存统计信息字符串
	 */
	public static String getCacheStats() {
		com.github.benmanes.caffeine.cache.stats.CacheStats stats = LBS_CACHE.stats();
		return String.format("LBS Cache Stats - Size: %d, HitRate: %.2f%%, Hits: %d, Misses: %d, Evictions: %d",
			LBS_CACHE.estimatedSize(),
			stats.hitRate() * 100,
			stats.hitCount(),
			stats.missCount(),
			stats.evictionCount());
	}

	/**
	 * 清空缓存（用于特殊情况下的手动清理）
	 */
	public static void clearCache() {
		long sizeBefore = LBS_CACHE.estimatedSize();
		LBS_CACHE.invalidateAll();
		logger.warn("手动清空LBS缓存，清空前大小: " + sizeBefore);
	}

	/**
	 * 测试主函数
	 * 用于测试LBS定位功能和缓存效果
	 */
	public static void main(String[] args) {
		System.out.println("========================================");
		System.out.println("LBS基站定位服务测试");
		System.out.println("========================================\n");

		// 打印配置信息
		System.out.println(LBSConfig.printConfig());

		// 测试数据
		String[] testData = {
			"460|1|6150|29878305",   // China Mobile - 中国移动
			"510|10|499|14091",       // Telkomsel - 西印尼时间 (UTC+7)
			"510|10|7248|79893259"    // Telkomsel - 中印尼时间 (UTC+8)
		};

		String[] descriptions = {
			"China Mobile (中国移动)",
			"Telkomsel - WIB (UTC+7) 西印尼时间",
			"Telkomsel - WITA (UTC+8) 中印尼时间"
		};

		System.out.println("开始测试基站定位查询...");
		System.out.println("========================================\n");

		// 第一轮查询：测试API调用
		System.out.println("【第一轮查询 - 测试API调用】");
		for (int i = 0; i < testData.length; i++) {
			System.out.println("\n测试 " + (i + 1) + ": " + descriptions[i]);
			System.out.println("输入数据: " + testData[i]);

			long startTime = System.currentTimeMillis();
			String result = query(testData[i]);
			long endTime = System.currentTimeMillis();

			System.out.println("查询结果: " + result);
			System.out.println("耗时: " + (endTime - startTime) + "ms");

			// 如果是印尼基站，测试反向地理编码
			if (testData[i].startsWith("510")) {
				System.out.println("\n  [反向地理编码测试]");
				// 提取经纬度信息进行测试
				String[] parts = result.split(",");
				if (parts.length > 1) {
					String addressInfo = parts[parts.length - 1];
					System.out.println("  地址信息: " + addressInfo);

					// 如果是经纬度格式，尝试直接调用反向地理编码
					if (addressInfo.contains("Lat:") && addressInfo.contains("Lon:")) {
						String lat = addressInfo.substring(addressInfo.indexOf("Lat:") + 4, addressInfo.indexOf(",")).trim();
						String lon = addressInfo.substring(addressInfo.indexOf("Lon:") + 4).trim();
						System.out.println("  提取经纬度: Lat=" + lat + ", Lon=" + lon);

						System.out.println("  开始反向地理编码...");
						long geoStartTime = System.currentTimeMillis();
						String geoAddress = reverseGeocode(lat, lon);
						long geoEndTime = System.currentTimeMillis();

						if (geoAddress != null) {
							System.out.println("  反向地理编码成功: " + geoAddress);
							System.out.println("  耗时: " + (geoEndTime - geoStartTime) + "ms");
						} else {
							System.out.println("  反向地理编码失败");
						}
					} else {
						System.out.println("  已包含地址信息，无需反向编码");
					}
				}
			}
		}

		// 打印缓存统计
		System.out.println("\n========================================");
		System.out.println("【缓存统计信息 - 第一轮后】");
		System.out.println(getCacheStats());
		System.out.println("========================================\n");

		// 第二轮查询：测试缓存命中
		System.out.println("\n【第二轮查询 - 测试缓存命中】");
		for (int i = 0; i < testData.length; i++) {
			System.out.println("\n测试 " + (i + 1) + ": " + descriptions[i]);
			System.out.println("输入数据: " + testData[i]);

			long startTime = System.currentTimeMillis();
			String result = query(testData[i]);
			long endTime = System.currentTimeMillis();

			System.out.println("查询结果: " + result);
			System.out.println("耗时: " + (endTime - startTime) + "ms (应该从缓存获取，非常快)");
		}

		// 打印最终缓存统计
		System.out.println("\n========================================");
		System.out.println("【最终缓存统计信息】");
		System.out.println(getCacheStats());
		System.out.println("========================================\n");

		// 性能对比总结
		System.out.println("\n【测试总结】");
		System.out.println("1. 第一轮查询：需要调用API，响应时间较长（200-500ms）");
		System.out.println("2. 第二轮查询：从缓存获取，响应时间极快（<1ms）");
		System.out.println("3. 缓存命中率应该为 50%（3次命中 / 6次总查询）");
		System.out.println("4. 缓存大小应该为 3（3个不同的基站）");
		System.out.println("5. 印尼基站：OpenCellID API + Nominatim 反向地理编码，返回具体地址");
		System.out.println("6. 中国基站：cellocation API，直接返回详细地址\n");

		System.out.println("测试完成！");
		System.out.println("========================================");
	}

}
