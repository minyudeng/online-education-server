package net.dmy.userserver.mq;

import lombok.extern.slf4j.Slf4j;
import net.dmy.common.mq.MqConstants;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import net.dmy.userserver.mapper.MessageMapper;
import net.dmy.common.pojo.entity.Message;


/**
 * @author dmy
 */
@Slf4j
@Service
@RocketMQMessageListener(topic = MqConstants.Topics.NOTIFICATION_TOPIC,
        consumerGroup = MqConstants.ConsumerGroups.NOTIFICATION_GROUP)
public class RocketMQConsumer implements RocketMQListener<Message> {

    @Autowired
    private MessageMapper messageMapper;

    @Override
	public void onMessage(Message message) {
        log.info("接收消息：" + message.toString());
        messageMapper.insert(message);
	}
}