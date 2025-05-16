package net.dmy.userserver.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 消息VO对象
 * 
 * @author dmy
 */
@Data
@Schema(description = "消息VO对象")
public class MessageVO {

    /**
     * 消息ID
     */
    @Schema(description = "消息ID")
    private String id;

    /**
     * 消息标题
     */
    @Schema(description = "消息标题")
    private String title;

    /**
     * 消息内容
     */
    @Schema(description = "消息内容")
    private String content;

    /**
     * 是否已读
     */
    @Schema(description = "是否已读")
    private boolean isRead;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private String createTime;

    /**
     * 消息类型
     */
    @Schema(description = "消息类型：SYSTEM-系统消息, COURSE-课程相关, DISCUSSION-讨论相关, PAYMENT-支付相关")
    private String type;

    /**
     * 跳转链接
     */
    @Schema(description = "跳转链接")
    private String link;
    
    /**
     * 发送者ID
     */
    @Schema(description = "发送者ID，-1表示系统消息")
    private long senderId;
    
    /**
     * 发送者头像
     */
    @Schema(description = "发送者头像URL")
    private String avatarUrl;
    
    /**
     * 发送者姓名
     */
    @Schema(description = "发送者姓名")
    private String senderName;
} 