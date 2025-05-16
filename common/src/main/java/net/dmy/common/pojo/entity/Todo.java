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
 * 待办事项实体类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("todo")
@Schema(description = "待办事项")
public class Todo {

	/**
	 * 待办事项ID
	 */
	@TableId(value = "id", type = IdType.AUTO)
	@Schema(description = "待办事项ID")
	private Long id;

	/**
	 * 待办事项标题
	 */
	@Schema(description = "待办事项标题", required = true)
	private String title;

	/**
	 * 优先级（高、中、低）
	 */
	@Schema(description = "优先级（高、中、低）", required = true)
	private String priority;

	/**
	 * 创建时间
	 */
	@JSONField(format = "yyyy-MM-dd HH:mm:ss")
	@Schema(description = "创建时间", required = true)
	private LocalDateTime createTime;

	/**
	 * 状态（0-待处理、1-进行中、2-已完成）
	 */
	@Schema(description = "状态（待处理、进行中、已完成）", required = true)
	private Integer status;

	/**
	 * 用户ID
	 */
	@Schema(description = "用户ID", required = true)
	private Long userId;

	/**
	 * 关联ID（可关联到课程、订单等）
	 */
	@Schema(description = "关联ID（可关联到课程、订单等）")
	private Long relatedId;

	/**
	 * 关联类型（course-课程、order-订单等）
	 */
	@Schema(description = "关联类型（course-课程、order-订单等）")
	private String relatedType;

	/**
	 * 详细描述
	 */
	@Schema(description = "详细描述")
	private String description;

	/**
	 * 截止时间
	 */
	@JSONField(format = "yyyy-MM-dd HH:mm:ss")
	@Schema(description = "截止时间")
	private LocalDateTime deadline;

}
