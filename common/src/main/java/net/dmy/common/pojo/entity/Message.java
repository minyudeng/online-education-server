package net.dmy.common.pojo.entity;

import com.alibaba.fastjson2.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 消息实体
 *
 * @author dmy
 */
@Data
@Schema(description = "消息实体")
public class Message {

	/**
	 * 消息ID
	 */
	@TableId(value = "id", type = IdType.AUTO)
	@Schema(description = "消息ID")
	private long id;

	/**
	 * 发送者ID
	 */
	@Schema(description = "发送者ID")
	private long senderId;

	/**
	 * 接收者ID
	 */
	@Schema(description = "接收者ID")
	private long receiverId;

	/**
	 * 关联课程ID
	 */
	@Schema(description = "关联课程ID")
	private long courseId;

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
	 * 发送时间
	 */
	@Schema(description = "发送时间")
	@JSONField(format = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime sendTime;

	/**
	 * 是否已读（0-未读、1-已读）
	 */
	@Schema(description = "是否已读（0-未读、1-已读）")
	private long isRead;

	/**
	 * 消息类型（question-提问、feedback-反馈等）
	 */
	@Schema(description = "消息类型（question-提问、feedback-反馈等）")
	private String messageType;

	/**
	 * 父消息ID（用于回复关系）
	 */
	@Schema(description = "父消息ID（用于回复关系）")
	private long parentId;

}
