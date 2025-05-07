package net.dmy.courseserver.model.vo;

import lombok.Data;

/**
 * @author dmy
 * @date 2025−05−06
 */
@Data
public class AssignmentForStudentVO {
    private Long assignmentId;
    private Long submissionId;
    private String title;
    private String description;
    private String deadline;
    private String status;
    private Integer score;
    private String feedback;
}