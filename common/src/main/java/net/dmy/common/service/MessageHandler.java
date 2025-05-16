package net.dmy.common.service;

import net.dmy.common.pojo.mq.Message;

/**
 * 消息处理接口
 * 各个业务服务需要实现此接口来处理特定类型的消息
 *
 * @param <T> 消息体类型
 */
public interface MessageHandler<T> {

    /**
     * 处理消息
     *
     * @param message 消息对象
     * @return 处理结果，true表示处理成功，false表示处理失败
     * @throws Exception 处理过程中可能抛出的异常
     */
    boolean handle(Message<T> message) throws Exception;

    /**
     * 获取处理器支持的主题
     *
     * @return 主题名称
     */
    String supportedTopic();

    /**
     * 获取处理器支持的标签
     * 如果返回null或空字符串，表示支持该主题下的所有标签
     *
     * @return 标签名称
     */
    default String supportedTag() {
        return null;
    }

    /**
     * 是否是顺序消费
     * 默认为false，表示并发消费
     *
     * @return true表示顺序消费，false表示并发消费
     */
    default boolean isOrderly() {
        return false;
    }

    /**
     * 获取消费者组
     * 默认为null，由框架根据主题和标签自动生成
     *
     * @return 消费者组名称
     */
    default String consumerGroup() {
        return null;
    }

    /**
     * 消息处理失败时的回调方法
     *
     * @param message   消息对象
     * @param exception 异常信息
     */
    default void onFailed(Message<T> message, Exception exception) {
        // 默认实现，可以由子类覆盖
    }

    /**
     * 消息处理成功时的回调方法
     *
     * @param message 消息对象
     */
    default void onSuccess(Message<T> message) {
        // 默认实现，可以由子类覆盖
    }

    /**
     * 最大重试次数
     * 默认为-1，表示无限重试
     *
     * @return 最大重试次数
     */
    default int maxRetryTimes() {
        return -1;
    }
} 