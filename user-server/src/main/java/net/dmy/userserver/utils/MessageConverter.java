package net.dmy.userserver.utils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import net.dmy.common.pojo.entity.Message;
import net.dmy.userserver.entity.UserProfile;
import net.dmy.userserver.mapper.UserProfileMapper;
import net.dmy.userserver.vo.MessageVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 消息对象转换工具类
 * 
 * @author dmy
 */
@Component
public class MessageConverter {
    private static final Logger log = LoggerFactory.getLogger(MessageConverter.class);
    @Autowired
    private UserProfileMapper userProfileMapper;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    // 系统头像路径
    private static final String SYSTEM_AVATAR = "/assets/系统头像.jpg";
    // 默认用户头像路径
    private static final String DEFAULT_AVATAR = "/assets/default-avatar.jpg";

    /**
     * 将消息实体转换为VO对象
     *
     * @param message 消息实体
     * @return 消息VO对象
     */
    public MessageVO convertToVO(Message message) {
        if (message == null) {
            return null;
        }

        MessageVO vo = new MessageVO();
        vo.setId(String.valueOf(message.getId()));
        
        // 根据消息类型处理标题
        String title = generateTitleByType(message.getMessageType(), message.getCourseId());
        vo.setTitle(message.getTitle() != null && !message.getTitle().isEmpty() ? message.getTitle() : title);
        
        vo.setContent(message.getContent());
        vo.setRead(message.getIsRead() == 1);
        
        if (message.getSendTime() != null) {
            vo.setCreateTime(message.getSendTime().format(DATE_FORMATTER));
        }
        
        // 映射消息类型
        vo.setType(mapMessageType(message.getMessageType()));
        
        // 设置发送者ID
        vo.setSenderId(message.getSenderId());
        
        // 设置发送者头像和姓名
        if (message.getSenderId() == -1) {
            // 系统消息使用系统头像
            vo.setAvatarUrl(SYSTEM_AVATAR);
            // 系统消息发送者姓名
            vo.setSenderName("系统通知");
        } else {
            // 从数据库获取用户信息
            UserProfile userProfile = userProfileMapper.selectOne(
                    new LambdaQueryWrapper<UserProfile>()
                            .eq(UserProfile::getUserId, message.getSenderId())
            );

            vo.setAvatarUrl(userProfile.getAvatar() != null && !userProfile.getAvatar().isEmpty()
                ? userProfile.getAvatar() : DEFAULT_AVATAR);

            if (userProfile.getNickName() != null && !userProfile.getNickName().isEmpty()) {
                vo.setSenderName(userProfile.getNickName());
            } else if (userProfile.getRealName() != null && !userProfile.getRealName().isEmpty()) {
                vo.setSenderName(userProfile.getRealName());
            }
        }
        
        // 生成可能的链接
        vo.setLink(generateLinkByType(message.getMessageType(), message.getCourseId()));
        
        return vo;
    }
    
    /**
     * 批量转换消息实体为VO对象
     *
     * @param messages 消息实体列表
     * @return 消息VO对象列表
     */
    public List<MessageVO> convertToVOList(List<Message> messages) {
        List<MessageVO> voList = new ArrayList<>();
        if (messages == null || messages.isEmpty()) {
            return voList;
        }
        
        for (Message message : messages) {
            MessageVO vo = convertToVO(message);
            if (vo != null) {
                voList.add(vo);
            }
        }
        
        return voList;
    }
    
    /**
     * 将消息类型映射为前端需要的类型
     *
     * @param messageType 后端消息类型
     * @return 前端消息类型
     */
    private static String mapMessageType(String messageType) {
        if (messageType == null) {
            return "SYSTEM";
        }
        
        switch (messageType) {
            case "question":
            case "feedback":
            case "discussion":
                return "DISCUSSION";
            case "course":
            case "assignment":
            case "material":
                return "COURSE";
            case "payment":
            case "refund":
                return "PAYMENT";
            default:
                return "SYSTEM";
        }
    }
    
    /**
     * 根据消息类型生成标题
     *
     * @param messageType 消息类型
     * @param courseId 课程ID
     * @return 消息标题
     */
    private static String generateTitleByType(String messageType, Long courseId) {
        if (messageType == null) {
            return "系统通知";
        }
        
        switch (messageType) {
            case "question":
                return "有新的问题回复";
            case "feedback":
                return "收到新的反馈";
            case "discussion":
                return "讨论区有新回复";
            case "course":
                return "课程更新通知";
            case "assignment":
                return "作业提醒";
            case "material":
                return "新课件发布";
            case "payment":
                return "支付成功通知";
            case "refund":
                return "退款通知";
            default:
                return "系统通知";
        }
    }
    
    /**
     * 根据消息类型生成跳转链接
     *
     * @param messageType 消息类型
     * @param courseId 课程ID
     * @return 跳转链接
     */
    private static String generateLinkByType(String messageType, Long courseId) {
        if (messageType == null || courseId == null || courseId <= 0) {
            return null;
        }
        
        switch (messageType) {
            case "question":
            case "discussion":
                return "/learn/" + courseId + "/discussion";
            case "enroll":
            case "course":
            case "material":
                return "/learn/" + courseId;
            case "assignment":
                return "/learn/" + courseId + "/assignments";
            case "payment":
            case "refund":
                return "/user/profile";
            default:
                return null;
        }
    }
} 