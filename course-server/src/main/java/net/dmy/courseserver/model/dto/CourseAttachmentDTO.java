package net.dmy.courseserver.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 课程附件DTO
 * 
 * @author dmy
 */
@Data
@Schema(description = "课程附件DTO")
public class CourseAttachmentDTO {
    
    @Schema(description = "附件ID")
    private Long id;
    
    @Schema(description = "课程ID")
    private Long courseId;
    
    @Schema(description = "小节ID")
    private Long sectionId;
    
    @Schema(description = "文件ID")
    private Long fileId;
    
    @Schema(description = "文件名称")
    private String fileName;
    
    @Schema(description = "文件URL")
    private String fileUrl;
    
    @Schema(description = "文件大小(字节)")
    private Long fileSize;
    
    @Schema(description = "文件类型")
    private String fileType;
} 