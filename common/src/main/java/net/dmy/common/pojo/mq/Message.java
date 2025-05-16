package net.dmy.common.pojo.mq;

import net.dmy.common.constants.MqConstants;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 通用消息实体类
 * 包含消息的基本属性，不依赖RocketMQ
 */
public class Message<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 消息ID
     */
    private String messageId;

    /**
     * 主题
     */
    private String topic;

    /**
     * 标签
     */
    private String tag;

    /**
     * 消息类型
     */
    private MqConstants.MessageType messageType;

    /**
     * 消息创建时间
     */
    private LocalDateTime createTime;

    /**
     * 消息体
     */
    private T body;

    /**
     * 消息属性，用于存储额外信息
     */
    private Map<String, Object> properties;

    /**
     * 延迟级别，只对延迟消息有效
     */
    private Integer delayLevel;

    /**
     * 业务键，用于消息幂等处理
     */
    private String keys;

    public Message() {
        this.messageId = UUID.randomUUID().toString().replace("-", "");
        this.createTime = LocalDateTime.now();
        this.properties = new HashMap<>();
        this.messageType = MqConstants.MessageType.NORMAL;
    }

    public Message(String topic, String tag, T body) {
        this();
        this.topic = topic;
        this.tag = tag;
        this.body = body;
    }

    public Message(String topic, String tag, T body, String keys) {
        this(topic, tag, body);
        this.keys = keys;
    }

    public static <T> Message<T> normal(String topic, String tag, T body) {
        Message<T> message = new Message<>(topic, tag, body);
        message.setMessageType(MqConstants.MessageType.NORMAL);
        return message;
    }

    public static <T> Message<T> delay(String topic, String tag, T body, Integer delayLevel) {
        Message<T> message = new Message<>(topic, tag, body);
        message.setMessageType(MqConstants.MessageType.DELAY);
        message.setDelayLevel(delayLevel);
        return message;
    }

    public static <T> Message<T> orderly(String topic, String tag, T body, String keys) {
        Message<T> message = new Message<>(topic, tag, body, keys);
        message.setMessageType(MqConstants.MessageType.ORDERLY);
        return message;
    }

    public static <T> Message<T> transaction(String topic, String tag, T body, String keys) {
        Message<T> message = new Message<>(topic, tag, body, keys);
        message.setMessageType(MqConstants.MessageType.TRANSACTION);
        return message;
    }

    public Message<T> addProperty(String key, Object value) {
        this.properties.put(key, value);
        return this;
    }

    public Object getProperty(String key) {
        return this.properties.get(key);
    }

    // Getter and Setter methods
    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public MqConstants.MessageType getMessageType() {
        return messageType;
    }

    public void setMessageType(MqConstants.MessageType messageType) {
        this.messageType = messageType;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public T getBody() {
        return body;
    }

    public void setBody(T body) {
        this.body = body;
    }

    public Map<String, Object> getProperties() {
        return properties;
    }

    public void setProperties(Map<String, Object> properties) {
        this.properties = properties;
    }

    public Integer getDelayLevel() {
        return delayLevel;
    }

    public void setDelayLevel(Integer delayLevel) {
        this.delayLevel = delayLevel;
    }

    public String getKeys() {
        return keys;
    }

    public void setKeys(String keys) {
        this.keys = keys;
    }

    @Override
    public String toString() {
        return "Message{" +
                "messageId='" + messageId + '\'' +
                ", topic='" + topic + '\'' +
                ", tag='" + tag + '\'' +
                ", messageType=" + messageType +
                ", createTime=" + createTime +
                ", body=" + body +
                ", properties=" + properties +
                ", delayLevel=" + delayLevel +
                ", keys='" + keys + '\'' +
                '}';
    }
} 