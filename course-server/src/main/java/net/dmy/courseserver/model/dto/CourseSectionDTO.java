package net.dmy.courseserver.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 课程小节DTO
 * 
 * @author dmy
 */
@Data
@Schema(description = "课程小节DTO")
public class CourseSectionDTO {
    
    @Schema(description = "小节ID")
    private Long id;
    
    @Schema(description = "课程ID")
    private Long courseId;
    
    @Schema(description = "章节ID")
    private Long chapterId;
    
    @Schema(description = "小节标题", required = true)
    private String title;
    
    @Schema(description = "小节描述")
    private String description;
    
    @Schema(description = "视频URL")
    private String videoUrl;
    
    @Schema(description = "视频时长(秒)")
    private Integer duration;
    
    @Schema(description = "是否免费：0-否，1-是")
    private Integer isFree;
    
    @Schema(description = "资源类型：1-视频，2-文档，3-图片，4-其他")
    private Integer resourceType;
    
    @Schema(description = "排序字段")
    private Integer sort;
    
    @Schema(description = "附件列表")
    private List<CourseAttachmentDTO> attachments;
} 