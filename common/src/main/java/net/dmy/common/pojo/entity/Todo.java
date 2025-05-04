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

  @TableId(value = "id", type = IdType.AUTO)
  @Schema(description = "待办事项ID")
  private Long id;
  
  @Schema(description = "待办事项标题", required = true)
  private String title;
  
  @Schema(description = "优先级（高、中、低）", required = true)
  private String priority;

  @JSONField(format = "yyyy-MM-dd HH:mm:ss")
  @Schema(description = "创建时间", required = true)
  private LocalDateTime createTime;
  
  @Schema(description = "状态（待处理、进行中、已完成）", required = true)
  private Integer status;

  @Schema(description = "用户ID", required = true)
  private Long userId;
  
  @Schema(description = "关联ID（可关联到课程、订单等）")
  private Long relatedId;
  
  @Schema(description = "关联类型（course-课程、order-订单等）")
  private String relatedType;
  
  @Schema(description = "详细描述")
  private String description;

  @JSONField(format = "yyyy-MM-dd HH:mm:ss")
  @Schema(description = "截止时间")
  private LocalDateTime deadline;
}
