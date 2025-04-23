package net.dmy.courseserver.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 课程评价DTO
 * 
 * @author dmy
 */
@Data
@Schema(description = "课程评价DTO")
public class CourseReviewDTO {
    
    @Schema(description = "评价ID")
    private Long id;
    
    @Schema(description = "课程ID", required = true)
    private Long courseId;
    
    @Schema(description = "用户ID", required = true)
    private Long userId;
    
    @Schema(description = "用户名称")
    private String userName;
    
    @Schema(description = "用户头像")
    private String userAvatar;
    
    @Schema(description = "评价内容", required = true)
    private String content;
    
    @Schema(description = "评分(1-5星)", required = true)
    private Integer rating;
    
    @Schema(description = "状态：0-待审核，1-已发布，2-已隐藏")
    private Integer status;
} 