package net.dmy.courseserver.model.entity;

import com.alibaba.fastjson2.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 课程选课实体类
 *
 * @author dmy
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("course_enrollment")
public class CourseEnrollment {

	/**
	 * 选课ID
	 */
	@TableId(type = IdType.AUTO)
	private Long id;

	/**
	 * 课程ID
	 */
	private Long courseId;

	/**
	 * 学生ID
	 */
	private Long userId;

	/**
	 * 选课时间
	 */
	private LocalDateTime enrollTime;

	/**
	 * 状态：0-退课，1-正常
	 */
	private Integer status;

	/**
	 * 支付记录ID
	 */
	private Long paymentId;

	/**
	 * 到期时间(针对限时课程)
	 */
	@JSONField(format = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime expiryTime;

}