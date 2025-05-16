package net.dmy.userserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.userserver.entity.Message;
import net.dmy.userserver.mapper.MessageMapper;
import net.dmy.userserver.service.MessageService;
import net.dmy.userserver.utils.MessageConverter;
import net.dmy.userserver.vo.MessageVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 消息服务实现类
 *
 * @author dmy
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {

    private final MessageConverter messageConverter;

    @Override
    public int getUnreadCount(Long userId) {
        return baseMapper.selectUnreadCount(userId);
    }

    @Override
    public Page<MessageVO> getMessageList(Long userId, int page, int size, String status) {
        // 构建查询条件
        LambdaQueryWrapper<Message> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Message::getReceiverId, userId);
        
        // 根据消息状态过滤
        if ("read".equals(status)) {
            queryWrapper.eq(Message::getIsRead, 1);
        } else if ("unread".equals(status)) {
            queryWrapper.eq(Message::getIsRead, 0);
        }
        
        // 按发送时间倒序排序
        queryWrapper.orderByDesc(Message::getSendTime);
        
        // 执行分页查询
        Page<Message> messagePage = new Page<>(page, size);
        Page<Message> resultPage = page(messagePage, queryWrapper);
        
        // 构建返回结果
        Page<MessageVO> voPage = new Page<>(resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
        List<MessageVO> voList = messageConverter.convertToVOList(resultPage.getRecords());
        voPage.setRecords(voList);
        
        return voPage;
    }

    @Override
    public MessageVO getMessageDetail(Long userId, Long messageId) {
        // 查询消息详情
        LambdaQueryWrapper<Message> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Message::getId, messageId)
                .eq(Message::getReceiverId, userId);
        
        Message message = getOne(queryWrapper);
        if (message == null) {
            return null;
        }
        
        return messageConverter.convertToVO(message);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean markAsRead(Long userId, Long messageId) {
        // 标记单条消息为已读
        LambdaUpdateWrapper<Message> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Message::getId, messageId)
                .eq(Message::getReceiverId, userId)
                .eq(Message::getIsRead, 0)
                .set(Message::getIsRead, 1);
        
        return update(updateWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean markAllAsRead(Long userId) {
        // 标记所有未读消息为已读
        LambdaUpdateWrapper<Message> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Message::getReceiverId, userId)
                .eq(Message::getIsRead, 0)
                .set(Message::getIsRead, 1);
        
        return update(updateWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean sendMessage(Message message) {
        // 发送新消息
        return save(message);
    }
}