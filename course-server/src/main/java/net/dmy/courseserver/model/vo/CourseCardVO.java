package net.dmy.courseserver.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 课程卡片VO，用于前端课程卡片展示
 *
 * @author dmy
 */
@Data
@Schema(description = "课程卡片数据视图对象")
public class CourseCardVO {

    @Schema(description = "课程ID")
    private Long id;

    @Schema(description = "课程标题")
    private String title;

    @Schema(description = "课程描述")
    private String description;
    
    @Schema(description = "课程封面图片URL")
    private String coverUrl;
    
    @Schema(description = "课程价格")
    private BigDecimal price;
    
    @Schema(description = "分类ID")
    private Long categoryId;
    
    @Schema(description = "难度级别：1-入门，2-初级，3-中级，4-高级")
    private Integer level;
    
    @Schema(description = "学习人数")
    private Integer learningCount;
    
    @Schema(description = "平均评分")
    private Double avgRating;
    
    @Schema(description = "教师名称")
    private String teacherName;
    
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
} 