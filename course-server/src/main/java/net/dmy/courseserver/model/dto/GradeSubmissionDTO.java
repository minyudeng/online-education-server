package net.dmy.courseserver.model.dto;

import lombok.Data;

/**
 * 批改作业DTO
 *
 * @author dmy
 */
@Data
public class GradeSubmissionDTO {
    
    /**
     * 提交ID
     */
    private Long id;
    
    /**
     * 得分
     */
    private Integer score;
    
    /**
     * 教师反馈
     */
    private String feedback;
} 