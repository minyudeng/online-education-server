package net.dmy.courseserver.model.entity;

import com.alibaba.fastjson2.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 讨论回复实体类
 *
 * @author dmy
 */
@Data
@TableName("discussion_reply")
public class DiscussionReply {

	/**
	 * 回复ID
	 */
	@TableId(type = IdType.AUTO)
	private Long id;

	/**
	 * 讨论ID
	 */
	private Long discussionId;

	/**
	 * 父回复ID，用于回复嵌套
	 */
	private Long parentId;

	/**
	 * 回复用户ID
	 */
	private Long userId;

	/**
	 * 回复内容
	 */
	private String content;

	/**
	 * 创建时间
	 */
	@JSONField(format = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime createTime;

	/**
	 * 更新时间
	 */
	@JSONField(format = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime updateTime;

	/**
	 * 是否删除：0-否，1-是
	 */
	@TableLogic
	private Integer isDeleted;

}