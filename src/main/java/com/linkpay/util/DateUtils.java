package com.linkpay.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Year;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 时间处理类
 *
 * @author Richard CHaN
 * @date 2026/01/15
 * @version v1.0.01
 */
public class DateUtils {
	/**yyyy-MM-dd HH:mm:ss*/
	public static final String YMDHMS_S = "yyyy-MM-dd HH:mm:ss";
	/**yyyyMMddHHmmss*/
	public static final String YMDHMS = "yyyyMMddHHmmss";
	/**yyyy-MM-dd*/
	public static final String Y4M2D2_S = "yyyy-MM-dd";
	/**yyyyMMdd*/
	public static final String Y4M2D2 = "yyyyMMdd";
	/**yyyyMM*/
	public static final String Y4M2 = "yyyyMM";
	/**HH:mm:ss*/
	public static final String HHMMSS_S = "HH:mm:ss";
	/**HHmmss*/
	public static final String HHMMSS = "HHmmss";

	public static final String[] patterns = new String[]{YMDHMS_S, YMDHMS, Y4M2D2_S, Y4M2D2, Y4M2, HHMMSS_S, HHMMSS};




	// 预定义格式
	private static final DateTimeFormatter MM_DD_FORMAT = DateTimeFormatter.ofPattern("MMdd");
	private static final DateTimeFormatter YYYY_MM_DD_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");
	private static final DateTimeFormatter YYYY_MM_DD_DASH_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
	private static final DateTimeFormatter HH_MM_SS_FORMAT = DateTimeFormatter.ofPattern("HHmmss");
	private static final DateTimeFormatter HH_MM_SS_COLON_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");
	private static final DateTimeFormatter DEFAULT_DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
	/**
	 * 是否闰年
	 */
	public boolean isLeapYear(int year) {
		return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
	}

	/**
	 * @description 返回当前月份的所有周一到周五的日期
	 * @param yyyyMM 如 2013/10
	 * @return
	 */
	public static List<String> WorkDate(String yyyyMM) {
		List<String> workdates = new ArrayList<String>();
		SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd");
		sdf1.setLenient(false);
		SimpleDateFormat sdf2 = new SimpleDateFormat("EEE");
		for (int i = 1; i < 32; i++) {
			try {
				Date date = sdf1.parse(yyyyMM + "-" + i);
				if (sdf2.format(date).equals("星期六") || sdf2.format(date).equals("星期日"))
					continue;
				else
					workdates.add(sdf1.format(date));
			} catch (ParseException e) {
				e.printStackTrace();
			}
		}
		return workdates;
	}

	/**
	 * 判断是否是周末
	 */
	public static boolean isWeekend(Date date) throws ParseException {
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		int day = cal.get(Calendar.DAY_OF_WEEK);
		if (day == Calendar.SATURDAY || day == Calendar.SUNDAY) {
			return true;
		} else {
			return false;
		}
	}

	/**
	 * 验证时间格式是否正确
	 *
	 * @param strDate
	 * @param dateFormat
	 * @return
	 */
	public static boolean isValidDate(String strDate, String dateFormat) {
		try {
			SimpleDateFormat sdf = new SimpleDateFormat(dateFormat);
			sdf.parse(strDate);
			return true;
		} catch (Exception e) {
			// 如果throw java.text.ParseException或者NullPointerException说明格式不对
			return false;
		}
	}

	/**
	 * @description: 获取时间
	 * @param: timeFormat: 预期日期格式：样例： yyyyMMddHHmmss
	 * @param: nextTime: 前后时间，单位：秒，获取当前时间传入0即可
	 * @return: 返回时间字符串
	 */
	public static String getTimeString(String formatStr, int nextTime) {
		Calendar beforeTime = Calendar.getInstance();
		beforeTime.add(Calendar.SECOND, nextTime);
		return new SimpleDateFormat(formatStr).format(beforeTime.getTime());
	}

	/**
	 * @description: 获取时间
	 * @param: nextTime: 前后时间，单位：秒，获取当前时间传入0即可
	 * @return: 返回date格式的时间
	 */
	public static Date getDateTime(int nextTime) {
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(new Date());
		calendar.add(Calendar.SECOND, nextTime);
		return calendar.getTime();
	}

	/**
	 * @description: 转换时间: 格式1 转换到 格式2，可对时间进行调整
	 * @param: nextTime: 前后时间，单位：秒，获取当前时间传入0即可
	 */
	public static String formatTime(String srcTime, String srcFormatStr, String dstFormatDst,
			int nextTime) throws ParseException {
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(new SimpleDateFormat(srcFormatStr).parse(srcTime));
		calendar.add(Calendar.SECOND, nextTime);
		return new SimpleDateFormat(dstFormatDst).format(calendar.getTime());
	}

	/**
	 * @description: date转时间字符串
	 * @param: timeFormat：格式,样例：yyyy-MM-dd HH:mm:ss
	 */
	public static String dateTimeToString(String formatStr, Date date) {
		return new SimpleDateFormat(formatStr).format(date);
	}

	/**
	 * @description: 时间字符串转date
	 * @param: timeFormat：格式,样例：yyyy-MM-dd HH:mm:ss
	 */
	public static Date stringToDateTime(String formatStr, String dateTime) throws ParseException {
		return new SimpleDateFormat(formatStr).parse(dateTime);
	}

	/**
	 * 获取两个时间之间的秒数，支持跨年
	 */
	public static long getSecondBetweenDate(Date date1, Date date2) {
		return Math.abs(date1.getTime() - date2.getTime()) / 1000;
	}

	/**
	 * 获取两个时间之间的实际秒数，支持跨年
	 */
	public static long getSecondBetweenDate(String formatStr1, String date1, String formatStr2,
			String date2) throws ParseException {
		Date date1Date = stringToDateTime(formatStr1, date1);
		Date date2Date = stringToDateTime(formatStr2, date2);
		return getSecondBetweenDate(date1Date, date2Date) / 1000;
	}

	/**
	 * 获取两个日期之间的实际天数，支持跨年
	 */
	public static Integer getDaysBetween(Calendar start, Calendar end) {
		if (start.after(end)) {
			Calendar swap = start;
			start = end;
			end = swap;
		}
		int days = end.get(Calendar.DAY_OF_YEAR) - start.get(Calendar.DAY_OF_YEAR);
		int y2 = end.get(Calendar.YEAR);
		if (start.get(Calendar.YEAR) != y2) {
			start = (Calendar) start.clone();
			do {
				days += start.getActualMaximum(Calendar.DAY_OF_YEAR);
				start.add(Calendar.YEAR, 1);
			} while (start.get(Calendar.YEAR) != y2);
		}
		return days;
	}

	/**
	 * 获取两个日期之间的实际天数，支持跨年
	 */
	public static Integer getDaysBetween(Date start, Date end) {
		Integer days = null;
		Calendar _start = Calendar.getInstance();
		_start.setTime(start);
		Calendar _end = Calendar.getInstance();
		_end.setTime(end);
		days = getDaysBetween(_start, _end);
		return days;
	}

	/**
	 * 获取指定日期是一年的哪一周
	 */
	public static long getWeekOfYear(String formatStr, String timeString) throws ParseException {
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(new SimpleDateFormat(formatStr).parse(timeString));
		return calendar.get(Calendar.WEEK_OF_YEAR);
	}

	/**
	 * 获取周的起始日期
	 */
	public static String getStartDayByWeek(String formatStr, int year, int weekNo) {
		Calendar cal = Calendar.getInstance();
		cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
		cal.set(Calendar.YEAR, year);
		cal.set(Calendar.WEEK_OF_YEAR, weekNo);
		cal.set(Calendar.HOUR_OF_DAY, 0);
		cal.set(Calendar.MINUTE, 0);
		cal.set(Calendar.SECOND, 0);
		return new SimpleDateFormat(formatStr).format(cal.getTime());
	}

	/**
	 * 获取周的截止日期
	 */
	public static String getEndDayByWeek(String formatStr, int year, int weekNo) {
		Calendar cal = Calendar.getInstance();
		cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
		cal.set(Calendar.YEAR, year);
		cal.set(Calendar.WEEK_OF_YEAR, weekNo);
		cal.add(Calendar.DAY_OF_WEEK, 6);
		cal.set(Calendar.HOUR_OF_DAY, 0);
		cal.set(Calendar.MINUTE, 0);
		cal.set(Calendar.SECOND, 0);
		return new SimpleDateFormat(formatStr).format(cal.getTime());
	}

	/**
	 * 当前时间递增秒钟
	 * @Date: 2018年2月3日 下午4:17:40 <br/>
	 * @author GuangMing
	 * @param date
	 * @param minute
	 * @return
	 */
	public static Date getNextSecond(Date date, int second) {
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(date);
		calendar.add(Calendar.SECOND, second);
		return calendar.getTime();
	}
	/*****
	 * 获取昨天日期
	 * @Title: getPreDate. <br/>
	 * @Description: TODO(这里用一句话描述这个方法的作用).<br/>
	 * @Date: 2018年12月18日 上午11:23:40 <br/>
	 * @author Administrator
	 * @return
	 * @since JDK 1.8
	 */
	public static String getPreDate(){
       //实例化当天的日期
        Date today = new Date();
        Date PreDate = new Date(today.getTime()-86400000L);
        String preDay = new SimpleDateFormat(Y4M2D2).format(PreDate);
        return preDay;
    }

	/**
	 * 计算两个时间相差（天、小时、分钟、秒）
	 *
	 * @param startTime
	 * @param endTime
	 * @param type
	 *            d-天,h-小时,m-分钟,s-秒
	 * @return
	 */
	public static Long dateDiff(Date startTime, Date endTime, String type) {
		long nd = 1000 * 24 * 60 * 60;// 一天的毫秒数
		long nh = 1000 * 60 * 60;// 一小时的毫秒数
		long nm = 1000 * 60;// 一分钟的毫秒数
		long ns = 1000;// 一秒钟的毫秒数
		// 获得两个时间的毫秒时间差异
		long diff = endTime.getTime() - startTime.getTime();

		if (type.equalsIgnoreCase("d")) {
			return diff / nd;
		} else if (type.equalsIgnoreCase("h")) {
			return diff / nh;
		} else if (type.equalsIgnoreCase("m")) {
			return diff / nm;
		} else if (type.equalsIgnoreCase("s")) {
			return diff / ns;
		}
		return 0L;
	}
	/*******
	 * 获取某月最后一天
	 * @Title: getLastDayOfMonth. <br/>
	 * @Description: TODO(这里用一句话描述这个方法的作用).<br/>
	 * @Date: 2019年9月20日 下午2:33:40 <br/>
	 * @author caizj
	 * @param yearMonth yyyymm
	 * @return yymmdd
	 * @since JDK 1.8
	 */
	public static String getLastDayOfMonth(String yearMonth) {
		int year = Integer.parseInt(yearMonth.substring(0,4));  //年
		int month = Integer.parseInt(yearMonth.substring(5,6)); //月
		Calendar cal = Calendar.getInstance();
		// 设置年份
		cal.set(Calendar.YEAR, year);
		// 设置月份
		cal.set(Calendar.MONTH, month - 1);
		// 获取某月最大天数
		int lastDay = cal.getActualMaximum(Calendar.DATE);
		// 设置日历中月份的最大天数
		cal.set(Calendar.DAY_OF_MONTH, lastDay);
		// 格式化日期
		SimpleDateFormat sdf = new SimpleDateFormat(Y4M2D2);
		return sdf.format(cal.getTime());
	}
	/**
     * 获取上一个月
     *
     * @return
     */
    public static String getLastMonth() {
        Calendar cal = Calendar.getInstance();
        cal.add(cal.MONTH, -1);
        SimpleDateFormat dft = new SimpleDateFormat(Y4M2);
        String lastMonth = dft.format(cal.getTime());
        return lastMonth;
    }

    /**
     * 判断当前hh:mm:ss 是否在时间段内
     * **/
    public static boolean timeCalendar(Date nowTime, Date amBeginTime, Date amEndTime, Date pmBeginTime, Date pmEndTime) {
        //设置当前时间
        Calendar date = Calendar.getInstance();
        date.setTime(nowTime);
        //设置开始时间
        Calendar amBegin = Calendar.getInstance();
        amBegin.setTime(amBeginTime);//上午开始时间
        Calendar pmBegin = Calendar.getInstance();
        pmBegin.setTime(pmBeginTime);//下午开始时间
        //设置结束时间
        Calendar amEnd = Calendar.getInstance();
        amEnd.setTime(amEndTime);//上午结束时间
        Calendar pmEnd = Calendar.getInstance();
        pmEnd.setTime(pmEndTime);//下午结束时间
        //处于开始时间之后，和结束时间之前的判断
        if ((date.after(amBegin) && date.before(amEnd)) || (date.after(pmBegin) && date.before(pmEnd))) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * 判断当前hh:mm:ss 是否在时间段内
     * **/
    public static boolean timeCalendar(Date nowTime, Date amBeginTime, Date amEndTime) {
        //设置当前时间
        Calendar date = Calendar.getInstance();
        date.setTime(nowTime);
        //设置开始时间
        Calendar amBegin = Calendar.getInstance();
        amBegin.setTime(amBeginTime);//开始时间

        //设置结束时间
        Calendar amEnd = Calendar.getInstance();
        amEnd.setTime(amEndTime);//结束时间

        //处于开始时间之后，和结束时间之前的判断
        if ((date.after(amBegin) && date.before(amEnd))) {
            return true;
        } else {
            return false;
        }
    }





	/**
	 * 1. MMDD 转成 YYYYMMDD
	 * @param mmdd 月份日期字符串（如：1225、0101）
	 * @return 完整日期字符串（如：20231225）
	 */
	public static String mmddToYyyymmdd(String mmdd) {
		return mmddToYyyymmdd(mmdd, null);
	}

	/**
	 * MMDD 转成 YYYYMMDD（指定年份）
	 * @param mmdd 月份日期字符串
	 * @param year 指定年份，如：2023。为null时使用当前年份
	 * @return 完整日期字符串
	 */
	public static String mmddToYyyymmdd(String mmdd, Integer year) {
		validateMmdd(mmdd);

		int currentYear = (year != null) ? year : Year.now().getValue();
		return java.lang.String.format("%04d%s", currentYear, mmdd);
	}

	/**
	 * 2. MMDD 转成 YYYY-MM-DD
	 * @param mmdd 月份日期字符串
	 * @return 标准日期字符串（如：2023-12-25）
	 */
	public static String mmddToYyyyMmDd(String mmdd) {
		return mmddToYyyyMmDd(mmdd, null);
	}

	/**
	 * MMDD 转成 YYYY-MM-DD（指定年份）
	 * @param mmdd 月份日期字符串
	 * @param year 指定年份
	 * @return 标准日期字符串
	 */
	public static String mmddToYyyyMmDd(String mmdd, Integer year) {
		validateMmdd(mmdd);

		int currentYear = (year != null) ? year : Year.now().getValue();
		String yyyymmdd = java.lang.String.format("%04d%s", currentYear, mmdd);

		try {
			LocalDate date = LocalDate.parse(yyyymmdd, YYYY_MM_DD_FORMAT);
			return date.format(YYYY_MM_DD_DASH_FORMAT);
		} catch (DateTimeParseException e) {
			throw new IllegalArgumentException("invalid date: " + mmdd, e);
		}
	}

	/**
	 * 3. HHMMSS 转成 HH:MM:SS
	 * @param hhmmss 时间字符串（如：235959、083000）
	 * @return 标准时间字符串（如：23:59:59、08:30:00）
	 */
	public static String hhmmssToHhMmSs(String hhmmss) {
		validateHhmmss(hhmmss);

		try {
			LocalTime time = LocalTime.parse(hhmmss, HH_MM_SS_FORMAT);
			return time.format(HH_MM_SS_COLON_FORMAT);
		} catch (DateTimeParseException e) {
			throw new IllegalArgumentException("无效的时间格式: " + hhmmss, e);
		}
	}

	/**
	 * 扩展功能：HHMMSS 转成 LocalTime 对象
	 */
	public static LocalTime hhmmssToLocalTime(String hhmmss) {
		validateHhmmss(hhmmss);
		return LocalTime.parse(hhmmss, HH_MM_SS_FORMAT);
	}

	/**
	 * 扩展功能：MMDD 转成 LocalDate 对象
	 */
	public static LocalDate mmddToLocalDate(String mmdd) {
		return mmddToLocalDate(mmdd, null);
	}

	public static LocalDate mmddToLocalDate(String mmdd, Integer year) {
		String yyyymmdd = mmddToYyyymmdd(mmdd, year);
		return LocalDate.parse(yyyymmdd, YYYY_MM_DD_FORMAT);
	}

	/**
	 * 智能转换：自动识别并转换日期时间
	 * @param input 输入字符串
	 * @return 格式化的日期时间字符串
	 */
	public static String smartConvert(String input) {
		if (input == null || input.trim().isEmpty()) {
			return "";
		}

		String trimmed = input.trim();

		// 判断格式并转换
		if (trimmed.matches("\\d{4}")) { // MMDD
			return mmddToYyyyMmDd(trimmed);
		} else if (trimmed.matches("\\d{6}")) { // HHMMSS
			return hhmmssToHhMmSs(trimmed);
		} else if (trimmed.matches("\\d{8}")) { // YYYYMMDD
			try {
				LocalDate date = LocalDate.parse(trimmed, YYYY_MM_DD_FORMAT);
				return date.format(YYYY_MM_DD_DASH_FORMAT);
			} catch (DateTimeParseException e) {
				return trimmed; // 返回原样
			}
		} else {
			return trimmed; // 无法识别，返回原样
		}
	}

	/**
	 * 组合日期和时间：YYYYMMDD + HHMMSS -> YYYY-MM-DD HH:MM:SS
	 */
	public static String combineDateTime(String yyyymmdd, String hhmmss) {
		validateYyyymmdd(yyyymmdd);
		validateHhmmss(hhmmss);

		try {
			LocalDate date = LocalDate.parse(yyyymmdd, YYYY_MM_DD_FORMAT);
			LocalTime time = LocalTime.parse(hhmmss, HH_MM_SS_FORMAT);
			LocalDateTime dateTime = LocalDateTime.of(date, time);
			return dateTime.format(DEFAULT_DATE_TIME_FORMAT);
		} catch (DateTimeParseException e) {
			throw new IllegalArgumentException("无效的日期时间格式", e);
		}
	}

	/**
	 * 组合日期和时间：YYYY-MM-DD  -> YYYYMMDD
	 */
	public static String yyyymmdd(String yyyymmdd) {
		return yyyymmdd.replaceAll("-", "");
	}

	/**
	 * 组合日期和时间：HH:MM:SS  -> hhmmss
	 */
	public static String hhmmss(String hhmmss) {
		return hhmmss.replaceAll(":", "");
	}
	/**
	 * 组合日期和时间：YYYY-MM-DD  HH:MM:SS -> YYYY-MM-DD HH:MM:SS
	 */
	public static String contactDateTime(String yyyymmdd, String hhmmss) {
		return yyyymmdd + " " + hhmmss;
	}


	/**
	 * 验证 MMDD 格式
	 */
	private static void validateMmdd(String mmdd) {
		if (mmdd == null || mmdd.length() != 4) {
			throw new IllegalArgumentException("MMDD Length Must Be 4");
		}

		if (!mmdd.matches("\\d{4}")) {
			throw new IllegalArgumentException("MMDD Must Be All Digits");
		}

		int month = Integer.parseInt(mmdd.substring(0, 2));
		int day = Integer.parseInt(mmdd.substring(2));

		if (month < 1 || month > 12) {
			throw new IllegalArgumentException("Month Must Be Between 01-12");
		}

		// 简单日期验证（不考虑闰年等复杂情况）
		if (day < 1 || day > 31) {
			throw new IllegalArgumentException("Day Must Be Between 01-31");
		}

		// 验证特定月份的天数
		if ((month == 4 || month == 6 || month == 9 || month == 11) && day > 30) {
			throw new IllegalArgumentException(month + " Month Can Only Have 30 Days");
		}

		if (month == 2 && day > 29) {
			throw new IllegalArgumentException("February Can Only Have 29 Days");
		}
	}

	/**
	 * 验证 HHMMSS 格式
	 */
	private static void validateHhmmss(String hhmmss) {
		if (hhmmss == null || hhmmss.length() != 6) {
			throw new IllegalArgumentException("HHMMSS Must Be 6 Digits");
		}

		if (!hhmmss.matches("\\d{6}")) {
			throw new IllegalArgumentException("HHMMSS Must Be All Digits");
		}

		int hour = Integer.parseInt(hhmmss.substring(0, 2));
		int minute = Integer.parseInt(hhmmss.substring(2, 4));
		int second = Integer.parseInt(hhmmss.substring(4));

		if (hour < 0 || hour > 23) {
			throw new IllegalArgumentException("Hour Must Be Between 00-23");
		}

		if (minute < 0 || minute > 59) {
			throw new IllegalArgumentException("Minute Must Be Between 00-59");
		}

		if (second < 0 || second > 59) {
			throw new IllegalArgumentException("Second Must Be Between 00-59");
		}
	}

	/**
	 * 验证 YYYYMMDD 格式
	 */
	private static void validateYyyymmdd(String yyyymmdd) {
		if (yyyymmdd == null || yyyymmdd.length() != 8) {
			throw new IllegalArgumentException("YYYYMMDD Must Be 8 Digits");
		}

		if (!yyyymmdd.matches("\\d{8}")) {
			throw new IllegalArgumentException("YYYYMMDD Must Be All Digits");
		}

		try {
			LocalDate.parse(yyyymmdd, YYYY_MM_DD_FORMAT);
		} catch (DateTimeParseException e) {
			throw new IllegalArgumentException("Invalid Date: " + yyyymmdd, e);
		}
	}

	/**
	 * 兼容旧版 Date/Calendar 的方法
	 */

	/**
	 * 使用 Calendar 将 MMDD 转成 YYYYMMDD
	 */
	public static String mmddToYyyymmddLegacy(String mmdd) {
		return mmddToYyyymmddLegacy(mmdd, null);
	}

	public static String mmddToYyyymmddLegacy(String mmdd, Integer year) {
		validateMmdd(mmdd);

		Calendar calendar = Calendar.getInstance();
		if (year != null) {
			calendar.set(Calendar.YEAR, year);
		}

		int month = Integer.parseInt(mmdd.substring(0, 2)) - 1; // Calendar月份从0开始
		int day = Integer.parseInt(mmdd.substring(2));

		calendar.set(Calendar.MONTH, month);
		calendar.set(Calendar.DAY_OF_MONTH, day);

		return java.lang.String.format("%04d%02d%02d",
				calendar.get(Calendar.YEAR),
				calendar.get(Calendar.MONTH) + 1,
				calendar.get(Calendar.DAY_OF_MONTH));
	}



}
