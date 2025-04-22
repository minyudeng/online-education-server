package net.dmy.fileserver.model.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文件响应DTO
 * @author dmy
 */
@Data
public class FileResponseDTO {
    /**
     * 文件ID
     */
    private Long id;
    
    /**
     * 文件名
     */
    private String fileName;
    
    /**
     * 原始文件名
     */
    private String originalFileName;
    
    /**
     * 业务类型
     */
    private String bizType;
    
    /**
     * 内容类型
     */
    private String contentType;
    
    /**
     * 文件大小（字节）
     */
    private Long fileSize;
    
    /**
     * 访问URL
     */
    private String url;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
} 