package net.dmy.courseserver.model.entity;

import com.alibaba.fastjson2.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 课程作业实体类
 *
 * @author dmy
 */
@Data
@TableName("course_assignment")
public class CourseAssignment {

	/**
	 * 作业ID
	 */
	@TableId(type = IdType.AUTO)
	private Long id;

	/**
	 * 课程ID
	 */
	private Long courseId;

	/**
	 * 作业标题
	 */
	private String title;

	/**
	 * 作业描述
	 */
	private String description;

	/**
	 * 开始时间
	 */
	private LocalDateTime startTime;

	/**
	 * 截止日期
	 */
	private LocalDateTime deadline;

	/**
	 * 0-待开始 1-进行中 2-已截止
	 */
	private Integer status;

	/**
	 * 总分
	 */
	private Integer totalScore;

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