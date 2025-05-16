package net.dmy.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * RocketMQ配置类
 * 用于从配置文件中读取RocketMQ相关配置
 */
@Configuration
@ConfigurationProperties(prefix = "rocketmq")
public class MqConfig {

    /**
     * NameServer地址，多个地址用分号分隔
     * 例如：127.0.0.1:9876;127.0.0.2:9876
     */
    private String nameServer;

    /**
     * 默认的生产者组
     */
    private String producerGroup;

    /**
     * 默认的消费者组
     */
    private String consumerGroup;

    /**
     * 是否开启消息轨迹
     */
    private boolean enableMessageTrace = false;

    /**
     * 消息最大长度，单位字节，默认4MB
     */
    private int maxMessageSize = 4 * 1024 * 1024;

    /**
     * 发送消息超时时间，单位毫秒，默认3000
     */
    private int sendMsgTimeout = 3000;

    /**
     * 发送失败重试次数，默认2
     */
    private int retryTimesWhenSendFailed = 2;

    /**
     * 异步发送失败重试次数，默认2
     */
    private int retryTimesWhenSendAsyncFailed = 2;

    /**
     * 消费者消费线程数，默认20
     */
    private int consumeThreadMin = 20;

    /**
     * 消费者最大消费线程数，默认64
     */
    private int consumeThreadMax = 64;

    /**
     * 消费失败重试次数，-1表示无限重试，默认16
     */
    private int maxReconsumeTimes = 16;

    /**
     * 消费者每次拉取消息数量，默认32
     */
    private int pullBatchSize = 32;

    /**
     * 消费者拉取消息间隔，单位毫秒，默认0
     */
    private long pullInterval = 0;

    /**
     * 消费者消费超时时间，单位分钟，默认15
     */
    private long consumeTimeout = 15;

    /**
     * 是否支持广播消费，默认false
     */
    private boolean broadcast = false;

    public String getNameServer() {
        return nameServer;
    }

    public void setNameServer(String nameServer) {
        this.nameServer = nameServer;
    }

    public String getProducerGroup() {
        return producerGroup;
    }

    public void setProducerGroup(String producerGroup) {
        this.producerGroup = producerGroup;
    }

    public String getConsumerGroup() {
        return consumerGroup;
    }

    public void setConsumerGroup(String consumerGroup) {
        this.consumerGroup = consumerGroup;
    }

    public boolean isEnableMessageTrace() {
        return enableMessageTrace;
    }

    public void setEnableMessageTrace(boolean enableMessageTrace) {
        this.enableMessageTrace = enableMessageTrace;
    }

    public int getMaxMessageSize() {
        return maxMessageSize;
    }

    public void setMaxMessageSize(int maxMessageSize) {
        this.maxMessageSize = maxMessageSize;
    }

    public int getSendMsgTimeout() {
        return sendMsgTimeout;
    }

    public void setSendMsgTimeout(int sendMsgTimeout) {
        this.sendMsgTimeout = sendMsgTimeout;
    }

    public int getRetryTimesWhenSendFailed() {
        return retryTimesWhenSendFailed;
    }

    public void setRetryTimesWhenSendFailed(int retryTimesWhenSendFailed) {
        this.retryTimesWhenSendFailed = retryTimesWhenSendFailed;
    }

    public int getRetryTimesWhenSendAsyncFailed() {
        return retryTimesWhenSendAsyncFailed;
    }

    public void setRetryTimesWhenSendAsyncFailed(int retryTimesWhenSendAsyncFailed) {
        this.retryTimesWhenSendAsyncFailed = retryTimesWhenSendAsyncFailed;
    }

    public int getConsumeThreadMin() {
        return consumeThreadMin;
    }

    public void setConsumeThreadMin(int consumeThreadMin) {
        this.consumeThreadMin = consumeThreadMin;
    }

    public int getConsumeThreadMax() {
        return consumeThreadMax;
    }

    public void setConsumeThreadMax(int consumeThreadMax) {
        this.consumeThreadMax = consumeThreadMax;
    }

    public int getMaxReconsumeTimes() {
        return maxReconsumeTimes;
    }

    public void setMaxReconsumeTimes(int maxReconsumeTimes) {
        this.maxReconsumeTimes = maxReconsumeTimes;
    }

    public int getPullBatchSize() {
        return pullBatchSize;
    }

    public void setPullBatchSize(int pullBatchSize) {
        this.pullBatchSize = pullBatchSize;
    }

    public long getPullInterval() {
        return pullInterval;
    }

    public void setPullInterval(long pullInterval) {
        this.pullInterval = pullInterval;
    }

    public long getConsumeTimeout() {
        return consumeTimeout;
    }

    public void setConsumeTimeout(long consumeTimeout) {
        this.consumeTimeout = consumeTimeout;
    }

    public boolean isBroadcast() {
        return broadcast;
    }

    public void setBroadcast(boolean broadcast) {
        this.broadcast = broadcast;
    }
} 