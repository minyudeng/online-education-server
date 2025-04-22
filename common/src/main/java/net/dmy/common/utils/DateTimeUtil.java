package net.dmy.common.utils;

import java.sql.Date;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * 日期时间工具类
 * 提供常用的日期时间转换和格式化功能
 * 
 * @author dmy
 * @date 2025−04−22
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
     * 将字符串转换为java.sql.Date对象
     * 
     * @param dateStr 日期字符串，格式为yyyy-MM-dd
     * @return java.sql.Date对象，如果转换失败返回null
     */
    public static Date parseToSqlDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) {
            return null;
        }
        
        try {
            return Date.valueOf(dateStr);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
    
    /**
     * 将字符串转换为java.sql.Date对象，如果转换失败则抛出异常
     * 
     * @param dateStr 日期字符串，格式为yyyy-MM-dd
     * @return java.sql.Date对象
     * @throws IllegalArgumentException 如果日期格式不正确
     */
    public static Date parseToSqlDateStrict(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) {
            throw new IllegalArgumentException("日期字符串不能为空");
        }
        
        return Date.valueOf(dateStr);
    }
    
    /**
     * 将java.sql.Date对象转换为字符串
     * 
     * @param date java.sql.Date对象
     * @return 格式化的日期字符串（yyyy-MM-dd），如果date为null，则返回null
     */
    public static String formatDate(Date date) {
        if (date == null) {
            return null;
        }
        
        return date.toString();
    }
    
    /**
     * 将java.util.Date对象转换为字符串
     * 
     * @param date java.util.Date对象
     * @param pattern 日期格式
     * @return 格式化的日期字符串，如果date为null，则返回null
     */
    public static String formatDate(java.util.Date date, String pattern) {
        if (date == null) {
            return null;
        }
        
        SimpleDateFormat formatter = new SimpleDateFormat(pattern);
        return formatter.format(date);
    }
    
    /**
     * 将字符串转换为java.util.Date对象
     * 
     * @param dateStr 日期字符串
     * @param pattern 日期格式
     * @return java.util.Date对象，如果转换失败返回null
     */
    public static java.util.Date parseDate(String dateStr, String pattern) {
        if (dateStr == null || dateStr.isEmpty()) {
            return null;
        }
        
        try {
            SimpleDateFormat formatter = new SimpleDateFormat(pattern);
            return formatter.parse(dateStr);
        } catch (ParseException e) {
            return null;
        }
    }
    
    /**
     * 获取当前日期的java.sql.Date对象
     * 
     * @return 当前日期的java.sql.Date对象
     */
    public static Date getCurrentSqlDate() {
        return new Date(System.currentTimeMillis());
    }
    
    /**
     * 获取当前时间的java.sql.Timestamp对象
     * 
     * @return 当前时间的java.sql.Timestamp对象
     */
    public static Timestamp getCurrentTimestamp() {
        return new Timestamp(System.currentTimeMillis());
    }
    
    /**
     * 校验日期字符串是否为有效的yyyy-MM-dd格式
     * 
     * @param dateStr 待校验的日期字符串
     * @return 如果是有效的日期格式返回true，否则返回false
     */
    public static boolean isValidDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) {
            return false;
        }
        
        try {
            LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
    
    /**
     * 将LocalDate转换为java.sql.Date
     * 
     * @param localDate LocalDate对象
     * @return java.sql.Date对象
     */
    public static Date toSqlDate(LocalDate localDate) {
        if (localDate == null) {
            return null;
        }
        return Date.valueOf(localDate);
    }
    
    /**
     * 将LocalDateTime转换为java.sql.Timestamp
     * 
     * @param localDateTime LocalDateTime对象
     * @return java.sql.Timestamp对象
     */
    public static Timestamp toTimestamp(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        return Timestamp.valueOf(localDateTime);
    }
    
    /**
     * 将java.sql.Date转换为LocalDate
     * 
     * @param date java.sql.Date对象
     * @return LocalDate对象
     */
    public static LocalDate toLocalDate(Date date) {
        if (date == null) {
            return null;
        }
        return date.toLocalDate();
    }
    
    /**
     * 将java.util.Date转换为LocalDate
     * 
     * @param date java.util.Date对象
     * @return LocalDate对象
     */
    public static LocalDate toLocalDate(java.util.Date date) {
        if (date == null) {
            return null;
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}