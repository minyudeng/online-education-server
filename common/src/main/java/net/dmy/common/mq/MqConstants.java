package net.dmy.common.mq;

/**
 * RocketMQ 相关常量
 */
public class MqConstants {

    /**
     * 消息类型
     */
    public enum MessageType {
        NORMAL,     // 普通消息
        ORDERLY,    // 顺序消息
        TRANSACTION, // 事务消息
        DELAY       // 延时消息
    }

    /**
     * 主题定义
     */
    public static final class Topics {
        // 用户服务相关主题
        public static final String USER_TOPIC = "user_topic";
        
        // 课程服务相关主题
        public static final String COURSE_TOPIC = "course_topic";
        
        // 订单支付相关主题
        public static final String ORDER_TOPIC = "order_topic";

        public static final String PAYMENT_TOPIC = "payment_topic";
        
        // 通知相关主题
        public static final String NOTIFICATION_TOPIC = "notification_topic";
        
        // 日志相关主题
        public static final String LOG_TOPIC = "log_topic";
    }

    /**
     * 标签定义
     */
    public static final class Tags {
        // 用户相关标签
        public static final String USER_REGISTER = "user_register";
        public static final String USER_LOGIN = "user_login";
        public static final String USER_UPDATE = "user_update";
        
        // 课程相关标签
        public static final String COURSE_CREATE = "course_create";
        public static final String COURSE_UPDATE = "course_update";
        public static final String COURSE_DELETE = "course_delete";
        public static final String COURSE_ENROLL = "course_enroll";
        
        // 订单相关标签
        public static final String ORDER_CREATE = "order_create";
        public static final String ORDER_PAY = "order_pay";
        public static final String ORDER_CANCEL = "order_cancel";
        
        // 支付相关标签
        public static final String PAYMENT_SUCCESS = "payment_success";
        public static final String PAYMENT_FAILED = "payment_failed";
        
        // 通知相关标签
        public static final String NOTIFICATION_EMAIL = "notification_email";
        public static final String NOTIFICATION_SMS = "notification_sms";
    }

    /**
     * 消费者组定义
     */
    public static final class ConsumerGroups {
        public static final String USER_GROUP = "user_consumer_group";
        public static final String COURSE_GROUP = "course_consumer_group";
        public static final String ORDER_GROUP = "order_consumer_group";
        public static final String PAYMENT_GROUP = "payment_consumer_group";
        public static final String NOTIFICATION_GROUP = "notification_consumer_group";
        public static final String LOG_GROUP = "log_consumer_group";
    }

    /**
     * 生产者组定义
     */
    public static final class ProducerGroups {
        public static final String USER_GROUP = "user_producer_group";
        public static final String COURSE_GROUP = "course_producer_group";
        public static final String ORDER_GROUP = "order_producer_group";
        public static final String PAYMENT_GROUP = "payment_producer_group";
        public static final String NOTIFICATION_GROUP = "notification_producer_group";
        public static final String LOG_GROUP = "log_producer_group";
    }
} 