package net.dmy.courseserver.mq;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.pojo.entity.Message;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.stereotype.Service;


/**
 * @author dmy
 * @date 2025−05−17
 */
@Service
@Slf4j
public class RocketMQProducer {
    @Resource
    private RocketMQTemplate rocketMQTemplate;

    /**
     * 发送通用消息，支持普通、延迟、顺序、事务消息
     */
    public <T> void sendMessage(String topic,Message message) {
        if (message== null) {
            log.warn("Message is null, skip send.");
            return;
        }
        rocketMQTemplate.syncSend(topic, message);
        log.info("Message send success:" + message);
    }
}