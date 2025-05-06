package net.dmy.courseserver.model.dto;

import lombok.Data;

/**
 * 作业DTO，用于创建和更新作业
 *
 * @author dmy
 */
@Data
public class AssignmentDTO {

    /**
     * 作业ID，创建时为null
     */
    private Long id;

    /**
     * 课程ID
     */
    private Long courseId;

    /**
     * 关联的小节ID，可选
     */
    private Long sectionId;

    /**
     * 作业标题
     */
    private String title;

    /**
     * 作业描述
     */
    private String description;

    /**
     * 开始时间
     */
    private String startTime;

    /**
     * 截止日期
     */
    private String deadline;

    /**
     * 总分，默认100分
     */
    private Integer totalScore = 100;
} 