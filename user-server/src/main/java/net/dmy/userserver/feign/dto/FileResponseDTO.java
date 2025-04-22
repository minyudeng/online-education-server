package net.dmy.userserver.feign.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * @author dmy
 */
@Data
public class FileResponseDTO {
    private Long id;
    private String fileName;
    private String originalFileName;
    private String bizType;
    private String contentType;
    private Long fileSize;
    private String url;
    private LocalDateTime createTime;
}