package net.dmy.courseserver.model.vo;

import lombok.Data;

/**
 * 作业视图对象，用于返回作业数据到前端
 *
 * @author dmy
 */
@Data
public class AssignmentVO {

    /**
     * 作业ID
     */
    private Long id;

    /**
     * 课程ID
     */
    private Long courseId;

    /**
     * 课程名称
     */
    private String courseName;

    /**
     * 关联的小节ID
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
    private String dueDate;

    /**
     * 状态：0-待开始 1-进行中 2-已截止
     */
    private Integer status;

    /**
     * 状态文本描述
     */
    private String statusText;

    /**
     * 总分
     */
    private Integer totalScore;

    /**
     * 提交数量
     */
    private Integer submissions;

    /**
     * 待批改数量
     */
    private Integer pending;

    /**
     * 已批改数量
     */
    private Integer graded;
} 