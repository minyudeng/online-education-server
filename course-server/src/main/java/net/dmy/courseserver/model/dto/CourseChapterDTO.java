package net.dmy.courseserver.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 课程章节DTO
 * 
 * @author dmy
 */
@Data
@Schema(description = "课程章节DTO")
public class CourseChapterDTO {
    
    @Schema(description = "章节ID")
    private Long id;
    
    @Schema(description = "课程ID")
    private Long courseId;
    
    @Schema(description = "章节标题", required = true)
    private String title;
    
    @Schema(description = "章节描述")
    private String description;
    
    @Schema(description = "排序字段")
    private Integer sort;
    
    @Schema(description = "小节列表")
    private List<CourseSectionDTO> sections;
} 