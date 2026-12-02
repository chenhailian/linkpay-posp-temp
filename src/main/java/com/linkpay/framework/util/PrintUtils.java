package com.linkpay.framework.util;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;

/**
 * 打印工具类
 * 支持将Bean List按表格方式打印
 *
 * @project linkpay-posp-merch-pool
 * @author CHAN
 * @date 2026-01-22
 */
public class PrintUtils {

	/**
	 * 是否使用ASCII字符绘制表格（默认true，兼容性更好）
	 */
	private static boolean useAscii = true;

	private static boolean isPrintTable = false;

	/**
	 * 设置是否使用ASCII字符绘制表格
	 * @param ascii true-使用ASCII字符(+|-), false-使用Unicode边框(┌┐└┘)
	 */
	public static void setUseAscii(boolean ascii) {
		useAscii = ascii;
	}

	/**
	 * 将Bean List按表格方式打印到日志（指定字段）
	 * 使用方式：PrintUtils.printAsTable(logger, list, "deviceId", "mccCode", "mccName");
	 *
	 * @param logger     日志对象
	 * @param list       Bean列表
	 * @param fieldNames 需要打印的字段名称（按顺序）
	 */
	public static void printAsTable(Log logger, List<?> list, String... fieldNames) {
		if(!PrintUtils.isPrintTable) return;
		if (list == null || list.isEmpty()) {
			logger.info("(empty list)");
			return;
		}
		if (fieldNames == null || fieldNames.length == 0) {
			// 未指定字段，打印全部字段
			fieldNames = getAllFieldNames(list.get(0));
			if (fieldNames.length == 0) {
				logger.info("(no fields found)");
				return;
			}
		}

		String tableStr = buildTableString(list, fieldNames);
		logger.info("\n" + tableStr);
	}

	/**
	 * 将Bean List按表格方式打印到控制台（指定字段）
	 *
	 * @param list       Bean列表
	 * @param fieldNames 需要打印的字段名称（按顺序）
	 */
	public static void printAsTable(List<?> list, String... fieldNames) {
		if(!PrintUtils.isPrintTable) return;
		if (list == null || list.isEmpty()) {
			System.out.println("(empty list)");
			return;
		}
		if (fieldNames == null || fieldNames.length == 0) {
			// 未指定字段，打印全部字段
			fieldNames = getAllFieldNames(list.get(0));
			if (fieldNames.length == 0) {
				System.out.println("(no fields found)");
				return;
			}
		}

		String tableStr = buildTableString(list, fieldNames);
		System.out.println(tableStr);
	}

	/**
	 * 构建表格字符串
	 *
	 * @param list       Bean列表
	 * @param fieldNames 字段名称数组
	 * @return 表格字符串
	 */
	private static String buildTableString(List<?> list, String... fieldNames) {
		// 存储每列的数据（包含表头）
		Map<String, List<String>> columnData = new LinkedHashMap<>();
		for (String fieldName : fieldNames) {
			List<String> values = new ArrayList<>();
			values.add(fieldName); // 表头
			columnData.put(fieldName, values);
		}

		// 获取每个Bean的字段值
		for (Object bean : list) {
			for (String fieldName : fieldNames) {
				String value = getFieldValue(bean, fieldName);
				columnData.get(fieldName).add(value);
			}
		}

		// 计算每列的最大宽度
		Map<String, Integer> columnWidths = new LinkedHashMap<>();
		for (String fieldName : fieldNames) {
			int maxWidth = 0;
			for (String value : columnData.get(fieldName)) {
				int width = getDisplayWidth(value);
				if (width > maxWidth) {
					maxWidth = width;
				}
			}
			columnWidths.put(fieldName, maxWidth);
		}

		// 构建表格
		StringBuilder sb = new StringBuilder();
		int totalRows = list.size() + 1; // 数据行 + 表头行

		// 绘制顶部边框
		sb.append(buildHorizontalLine(columnWidths, fieldNames, '┌', '┬', '┐'));
		sb.append("\n");

		// 绘制表头
		sb.append(buildDataRow(columnData, columnWidths, fieldNames, 0));
		sb.append("\n");

		// 绘制表头与数据的分隔线
		sb.append(buildHorizontalLine(columnWidths, fieldNames, '├', '┼', '┤'));
		sb.append("\n");

		// 绘制数据行
		for (int i = 1; i < totalRows; i++) {
			sb.append(buildDataRow(columnData, columnWidths, fieldNames, i));
			sb.append("\n");
		}

		// 绘制底部边框
		sb.append(buildHorizontalLine(columnWidths, fieldNames, '└', '┴', '┘'));

		return sb.toString();
	}

	/**
	 * 构建水平分隔线
	 */
	private static String buildHorizontalLine(Map<String, Integer> columnWidths, String[] fieldNames,
			char left, char middle, char right) {
		StringBuilder sb = new StringBuilder();
		char hLine = useAscii ? '-' : '─';
		sb.append(useAscii ? '+' : left);
		for (int i = 0; i < fieldNames.length; i++) {
			int width = columnWidths.get(fieldNames[i]);
			for (int j = 0; j < width + 2; j++) {
				sb.append(hLine);
			}
			if (i < fieldNames.length - 1) {
				sb.append(useAscii ? '+' : middle);
			}
		}
		sb.append(useAscii ? '+' : right);
		return sb.toString();
	}

	/**
	 * 构建数据行
	 */
	private static String buildDataRow(Map<String, List<String>> columnData, Map<String, Integer> columnWidths,
			String[] fieldNames, int rowIndex) {
		StringBuilder sb = new StringBuilder();
		char vLine = useAscii ? '|' : '│';
		sb.append(vLine);
		for (String fieldName : fieldNames) {
			String value = columnData.get(fieldName).get(rowIndex);
			int width = columnWidths.get(fieldName);
			sb.append(" ");
			sb.append(padRight(value, width));
			sb.append(" ");
			sb.append(vLine);
		}
		return sb.toString();
	}

	/**
	 * 获取Bean的字段值
	 *
	 * @param bean      Bean对象
	 * @param fieldName 字段名称
	 * @return 字段值的字符串表示
	 */
	private static String getFieldValue(Object bean, String fieldName) {
		try {
			// 构建getter方法名
			String getterName = "get" + fieldName.substring(0, 1).toUpperCase() + fieldName.substring(1);
			Method getter = bean.getClass().getMethod(getterName);
			Object value = getter.invoke(bean);
			return value != null ? value.toString() : "null";
		} catch (Exception e) {
			// 尝试使用 is 前缀（用于boolean类型）
			try {
				String isGetterName = "is" + fieldName.substring(0, 1).toUpperCase() + fieldName.substring(1);
				Method getter = bean.getClass().getMethod(isGetterName);
				Object value = getter.invoke(bean);
				return value != null ? value.toString() : "null";
			} catch (Exception e2) {
				return "N/A";
			}
		}
	}

	/**
	 * 通过反射获取Bean的所有字段名（根据getter方法）
	 *
	 * @param bean Bean对象
	 * @return 字段名数组
	 */
	private static String[] getAllFieldNames(Object bean) {
		if (bean == null) {
			return new String[0];
		}
		List<String> fieldNames = new ArrayList<>();
		Method[] methods = bean.getClass().getMethods();
		for (Method method : methods) {
			String methodName = method.getName();
			// 跳过Object类的方法和无参数的getter
			if (method.getParameterCount() > 0) {
				continue;
			}
			if (method.getReturnType() == void.class) {
				continue;
			}
			// 跳过 getClass 方法
			if ("getClass".equals(methodName)) {
				continue;
			}
			// 处理 getXxx 方法
			if (methodName.startsWith("get") && methodName.length() > 3) {
				String fieldName = methodName.substring(3, 4).toLowerCase() + methodName.substring(4);
				fieldNames.add(fieldName);
			}
			// 处理 isXxx 方法（boolean类型）
			else if (methodName.startsWith("is") && methodName.length() > 2
					&& (method.getReturnType() == boolean.class || method.getReturnType() == Boolean.class)) {
				String fieldName = methodName.substring(2, 3).toLowerCase() + methodName.substring(3);
				fieldNames.add(fieldName);
			}
		}
		return fieldNames.toArray(new String[0]);
	}

	/**
	 * 计算字符串的显示宽度（考虑中文、全角字符）
	 *
	 * @param str 字符串
	 * @return 显示宽度
	 */
	private static int getDisplayWidth(String str) {
		if (str == null) {
			return 4; // "null"的长度
		}
		int width = 0;
		for (char c : str.toCharArray()) {
			width += getCharWidth(c);
		}
		return width;
	}

	/**
	 * 获取单个字符的显示宽度
	 * 参考 East Asian Width 标准
	 *
	 * @param c 字符
	 * @return 显示宽度（1或2）
	 */
	private static int getCharWidth(char c) {
		// CJK 统一汉字基本区 (U+4E00 - U+9FFF)
		if (c >= 0x4E00 && c <= 0x9FFF) {
			return 2;
		}
		// CJK 统一汉字扩展A (U+3400 - U+4DBF)
		if (c >= 0x3400 && c <= 0x4DBF) {
			return 2;
		}
		// CJK 统一汉字扩展B-F 等 (U+20000+) 需要代理对，这里简化处理
		// CJK 兼容汉字 (U+F900 - U+FAFF)
		if (c >= 0xF900 && c <= 0xFAFF) {
			return 2;
		}
		// 全角ASCII、全角标点 (U+FF00 - U+FFEF)
		if (c >= 0xFF00 && c <= 0xFFEF) {
			return 2;
		}
		// CJK 符号和标点 (U+3000 - U+303F)
		if (c >= 0x3000 && c <= 0x303F) {
			return 2;
		}
		// 日文平假名 (U+3040 - U+309F)
		if (c >= 0x3040 && c <= 0x309F) {
			return 2;
		}
		// 日文片假名 (U+30A0 - U+30FF)
		if (c >= 0x30A0 && c <= 0x30FF) {
			return 2;
		}
		// 韩文音节 (U+AC00 - U+D7AF)
		if (c >= 0xAC00 && c <= 0xD7AF) {
			return 2;
		}
		// 韩文字母 (U+1100 - U+11FF)
		if (c >= 0x1100 && c <= 0x11FF) {
			return 2;
		}
		// CJK 部首 (U+2E80 - U+2EFF)
		if (c >= 0x2E80 && c <= 0x2EFF) {
			return 2;
		}
		// CJK 笔画 (U+31C0 - U+31EF)
		if (c >= 0x31C0 && c <= 0x31EF) {
			return 2;
		}
		// 其他单字节字符
		return 1;
	}

	/**
	 * 右填充字符串到指定显示宽度
	 *
	 * @param str         原始字符串
	 * @param targetWidth 目标显示宽度
	 * @return 填充后的字符串
	 */
	private static String padRight(String str, int targetWidth) {
		if (str == null) {
			str = "null";
		}
		int currentWidth = getDisplayWidth(str);
		int padding = targetWidth - currentWidth;
		if (padding <= 0) {
			return str;
		}
		StringBuilder sb = new StringBuilder(str);
		for (int i = 0; i < padding; i++) {
			sb.append(' ');
		}
		return sb.toString();
	}

	/**
	 * 将单个Bean按表格方式打印到日志
	 *
	 * @param logger     日志对象
	 * @param bean       Bean对象
	 * @param fieldNames 需要打印的字段名称
	 */
	public static void printAsKeyValue(Log logger, Object bean, String... fieldNames) {
		if (bean == null) {
			logger.info("(null)");
			return;
		}
		if (fieldNames == null || fieldNames.length == 0) {
			// 未指定字段，打印全部字段
			fieldNames = getAllFieldNames(bean);
			if (fieldNames.length == 0) {
				logger.info("(no fields found)");
				return;
			}
		}

		// 将单个Bean包装成List，复用表格打印逻辑
		List<Object> singleItemList = new ArrayList<>();
		singleItemList.add(bean);
		String tableStr = buildTableString(singleItemList, fieldNames);
		logger.info("\n" + tableStr);
	}

	/**
	 * 将单个Bean按表格方式打印到控制台
	 *
	 * @param bean       Bean对象
	 * @param fieldNames 需要打印的字段名称
	 */
	public static void printAsKeyValue(Object bean, String... fieldNames) {
		if(!PrintUtils.isPrintTable) return;
		if (bean == null) {
			System.out.println("(null)");
			return;
		}
		if (fieldNames == null || fieldNames.length == 0) {
			// 未指定字段，打印全部字段
			fieldNames = getAllFieldNames(bean);
			if (fieldNames.length == 0) {
				System.out.println("(no fields found)");
				return;
			}
		}

		// 将单个Bean包装成List，复用表格打印逻辑
		List<Object> singleItemList = new ArrayList<>();
		singleItemList.add(bean);
		String tableStr = buildTableString(singleItemList, fieldNames);
		System.out.println(tableStr);
	}

	public static void setEnablePrintTable(boolean printTable) {
		PrintUtils.isPrintTable = printTable;
	}
}
