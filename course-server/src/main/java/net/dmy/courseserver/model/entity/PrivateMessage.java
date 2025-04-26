package net.dmy.courseserver.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 私信实体类
 * 
 * @author dmy
 */
@Data
@TableName("private_message")
public class PrivateMessage {
    
    /**
     * 消息ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 发送者ID
     */
    private Long fromUserId;
    
    /**
     * 接收者ID
     */
    private Long toUserId;
    
    /**
     * 消息内容
     */
    private String content;
    
    /**
     * 是否已读：0-未读，1-已读
     */
    private Integer isRead;
    
    /**
     * 相关课程ID，可为空
     */
    private Long courseId;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
} 