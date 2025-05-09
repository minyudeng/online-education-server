package net.dmy.courseserver.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @author dmy
 * @date 2025−05−09
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CourseShowVO {

	private Integer id;

	private String title;

	private String description;

	private String coverUrl;

	private BigDecimal price;

	/**
	 * 课程状态：课程状态：0-草稿，1-审核中, 2-已发布，3-已下架
	 */
	private Integer status;

	/**
	 * 教师ID
	 */
	private Long teacherId;

	private Long categoryId;

	/**
	 * 学习人数
	 */
	private Integer learningCount;

	/**
	 * 课程总时长(分钟)
	 */
	private Integer duration;

	/**
	 * 难度级别：1-入门，2-初级，3-中级，4-高级
	 */
	private Integer level;

	private String categoryName;

	/**
	 * 创建时间
	 */
	private String createTime;

	private Boolean isEnrollment;

}