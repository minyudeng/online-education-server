package net.dmy.common.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 日期时间工具类 提供常用的日期时间转换和格式化功能
 *
 * @author dmy
 * &#064;date  2025−04−22
 */
public class DateTimeUtil {

	/**
	 * 标准日期格式：yyyy-MM-dd
	 */
	public static final String DATE_PATTERN = "yyyy-MM-dd";

	/**
	 * 标准日期时间格式：yyyy-MM-dd HH:mm:ss
	 */
	public static final String DATETIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

	/**
	 * LocalDateTime转String
	 * 
	 * @param localDateTime 日期时间
	 * @return 格式化后的字符串
	 */
	public static String formatDateTime(LocalDateTime localDateTime) {
		return formatDateTime(localDateTime, DATETIME_PATTERN);
	}
	
	/**
	 * LocalDateTime转String，使用指定格式
	 * 
	 * @param localDateTime 日期时间
	 * @param pattern 格式
	 * @return 格式化后的字符串
	 */
	public static String formatDateTime(LocalDateTime localDateTime, String pattern) {
		if (localDateTime == null) {
			return null;
		}
		return localDateTime.format(DateTimeFormatter.ofPattern(pattern));
	}
	
	/**
	 * String转LocalDateTime
	 * 
	 * @param dateTimeStr 日期时间字符串
	 * @return LocalDateTime对象
	 */
	public static LocalDateTime parseDateTime(String dateTimeStr) {
		return parseDateTime(dateTimeStr, DATETIME_PATTERN);
	}
	
	/**
	 * String转LocalDateTime，使用指定格式
	 * 
	 * @param dateTimeStr 日期时间字符串
	 * @param pattern 格式
	 * @return LocalDateTime对象
	 */
	public static LocalDateTime parseDateTime(String dateTimeStr, String pattern) {
		if (dateTimeStr == null || dateTimeStr.isEmpty()) {
			return null;
		}
		return LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ofPattern(pattern));
	}
}