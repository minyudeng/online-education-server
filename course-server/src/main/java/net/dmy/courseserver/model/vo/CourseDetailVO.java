package net.dmy.courseserver.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.dmy.courseserver.model.dto.CourseChapterDTO;
import net.dmy.courseserver.model.dto.CourseReviewDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 课程详情视图对象
 * 
 * @author dmy
 */
@Data
@Schema(description = "课程详情视图对象")
public class CourseDetailVO {
    
    @Schema(description = "课程ID")
    private Long id;
    
    @Schema(description = "课程标题")
    private String title;
    
    @Schema(description = "课程描述")
    private String description;
    
    @Schema(description = "课程封面URL")
    private String coverUrl;
    
    @Schema(description = "课程价格")
    private BigDecimal price;
    
    @Schema(description = "课程状态：0-草稿，1-已发布，2-已下架")
    private Integer status;
    
    @Schema(description = "课程状态描述")
    private String statusDesc;
    
    @Schema(description = "教师ID")
    private Long teacherId;
    
    @Schema(description = "教师姓名")
    private String teacherName;
    
    @Schema(description = "课程分类ID")
    private Long categoryId;
    
    @Schema(description = "学习人数")
    private Integer learningCount;
    
    @Schema(description = "课程总时长(分钟)")
    private Integer duration;
    
    @Schema(description = "难度级别：1-入门，2-初级，3-中级，4-高级")
    private Integer level;
    
    @Schema(description = "难度级别描述")
    private String levelDesc;
    
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
    
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
    
    @Schema(description = "课程章节列表")
    private List<CourseChapterDTO> chapters;
    
    @Schema(description = "课程评价列表")
    private List<CourseReviewDTO> reviews;
    
    @Schema(description = "课程平均评分")
    private Double avgRating;
    
    @Schema(description = "评价总数")
    private Integer reviewCount;
    
    @Schema(description = "是否收藏")
    private Boolean isFavorite;
} 