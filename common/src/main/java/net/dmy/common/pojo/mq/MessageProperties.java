package net.dmy.common.pojo.mq;

/**
 * 消息属性常量类
 * 定义消息中可以设置的属性名称
 */
public class MessageProperties {

    /**
     * 发送者ID
     */
    public static final String SENDER_ID = "X-SENDER-ID";
    
    /**
     * 发送时间戳
     */
    public static final String TIMESTAMP = "X-TIMESTAMP";
    
    /**
     * 消息重试次数
     */
    public static final String RETRY_TIMES = "X-RETRY-TIMES";
    
    /**
     * 消息优先级
     */
    public static final String PRIORITY = "X-PRIORITY";
    
    /**
     * 消息来源
     */
    public static final String SOURCE = "X-SOURCE";
    
    /**
     * 消息批次ID
     */
    public static final String BATCH_ID = "X-BATCH-ID";
    
    /**
     * 是否需要回执
     */
    public static final String NEED_RECEIPT = "X-NEED-RECEIPT";
    
    /**
     * 消息过期时间
     */
    public static final String EXPIRE_TIME = "X-EXPIRE-TIME";
    
    /**
     * 消息跟踪ID
     */
    public static final String TRACE_ID = "X-TRACE-ID";
    
    /**
     * 消息版本
     */
    public static final String VERSION = "X-VERSION";
    
    /**
     * 用户ID
     */
    public static final String USER_ID = "X-USER-ID";

    /**
     * 消息投递模式
     */
    public enum DeliveryMode {
        /**
         * 最多一次投递
         */
        AT_MOST_ONCE,
        
        /**
         * 至少一次投递
         */
        AT_LEAST_ONCE,
        
        /**
         * 精确一次投递
         */
        EXACTLY_ONCE
    }
} 