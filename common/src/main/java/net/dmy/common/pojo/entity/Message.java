package net.dmy.common.pojo.entity;

import com.alibaba.fastjson2.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 消息实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("message")
@Schema(description = "消息")
public class Message {
  
  /**
   * 消息ID
   */
  @TableId(value = "id", type = IdType.AUTO)
  @Schema(description = "消息ID")
  private Long id;
  
  /**
   * 发送者ID
   */
  @Schema(description = "发送者ID", required = true)
  private Long senderId;
  
  /**
   * 接收者ID
   */
  @Schema(description = "接收者ID", required = true)
  private Long receiverId;
  
  /**
   * 关联课程ID
   */
  @Schema(description = "关联课程ID")
  private Long courseId;

  /**
   * 标题
   */
  @Schema(description = "标题")
  private String title;
  
  /**
   * 消息内容
   */
  @Schema(description = "消息内容", required = true)
  private String content;
  
  /**
   * 发送时间
   */
  @JSONField(format = "yyyy-MM-dd HH:mm:ss")
  @Schema(description = "发送时间", required = true)
  private LocalDateTime sendTime;
  
  /**
   * 是否已读（0-未读、1-已读）
   */
  @Schema(description = "是否已读（0-未读、1-已读）")
  private Integer isRead;
  
  /**
   * 消息类型（question-提问、feedback-反馈等）
   */
  @Schema(description = "消息类型（question-提问、feedback-反馈等）")
  private String messageType;
  
  /**
   * 父消息ID（用于回复关系）
   */
  @Schema(description = "父消息ID（用于回复关系）")
  private Long parentId;
}
