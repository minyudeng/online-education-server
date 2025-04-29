package net.dmy.courseserver.model.entity;

import com.alibaba.fastjson2.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 课程章节实体类
 *
 * @author dmy
 */
@Data
@TableName("course_chapter")
public class CourseChapter {

	/**
	 * 章节ID
	 */
	@TableId(type = IdType.AUTO)
	private Long id;

	/**
	 * 课程ID
	 */
	private Long courseId;

	/**
	 * 章节标题
	 */
	private String title;

	/**
	 * 章节描述
	 */
	private String description;

	/**
	 * 排序字段
	 */
	private Integer sort;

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