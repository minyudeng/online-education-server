package net.dmy.courseserver.model.dto;

import lombok.Data;

/**
 * @author dmy
 * @date 2025−05−07
 */
@Data
public class SubmitAssignmentDTO {
    private Long assignmentId;
    private Long userId;
    private String content;
    private String attachmentIds;
}