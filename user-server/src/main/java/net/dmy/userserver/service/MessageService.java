package net.dmy.userserver.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import net.dmy.userserver.entity.Message;
import net.dmy.userserver.vo.MessageVO;

import java.util.List;

/**
 * 消息服务接口
 *
 * @author dmy
 */
public interface MessageService {

    /**
     * 获取用户未读消息数量
     *
     * @param userId 用户ID
     * @return 未读消息数量
     */
    int getUnreadCount(Long userId);

    /**
     * 分页获取用户消息列表
     *
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页大小
     * @param status 消息状态(read/unread/all)
     * @return 消息分页结果
     */
    Page<MessageVO> getMessageList(Long userId, int page, int size, String status);

    /**
     * 获取消息详情
     *
     * @param userId 用户ID
     * @param messageId 消息ID
     * @return 消息详情
     */
    MessageVO getMessageDetail(Long userId, Long messageId);

    /**
     * 标记消息为已读
     *
     * @param userId 用户ID
     * @param messageId 消息ID
     * @return 操作结果
     */
    boolean markAsRead(Long userId, Long messageId);

    /**
     * 标记用户所有消息为已读
     *
     * @param userId 用户ID
     * @return 操作结果
     */
    boolean markAllAsRead(Long userId);

    /**
     * 发送消息
     *
     * @param message 消息对象
     * @return 操作结果
     */
    boolean sendMessage(Message message);
}