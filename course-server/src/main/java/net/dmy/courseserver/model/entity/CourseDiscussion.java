package net.dmy.courseserver.model.entity;

import com.alibaba.fastjson2.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 课程讨论区实体类
 *
 * @author dmy
 */
@Data
@TableName("course_discussion")
public class CourseDiscussion {

	/**
	 * 讨论ID
	 */
	@TableId(type = IdType.AUTO)
	private Long id;

	/**
	 * 课程ID
	 */
	private Long courseId;

	/**
	 * 发起人ID
	 */
	private Long userId;

	/**
	 * 讨论标题
	 */
	private String title;

	/**
	 * 讨论内容
	 */
	private String content;

	/**
	 * 浏览数量
	 */
	private Integer viewCount;

	/**
	 * 点赞数量
	 */
	private Integer likeCount;

	/**
	 * 回复数量
	 */
	private Integer repliesCount;

	/**
	 * 是否解决：0-否，1-是
	 */
	private Integer isResolved;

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