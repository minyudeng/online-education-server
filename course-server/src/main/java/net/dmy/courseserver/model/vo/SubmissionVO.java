package net.dmy.courseserver.model.vo;

import lombok.Data;

/**
 * 作业提交视图对象，用于返回学生提交数据到前端
 *
 * @author dmy
 */
@Data
public class SubmissionVO {

    /**
     * 提交ID
     */
    private Long id;

    /**
     * 作业ID
     */
    private Long assignmentId;

    /**
     * 作业标题
     */
    private String assignment;

    /**
     * 课程名称
     */
    private String course;

    /**
     * 学生ID
     */
    private Long userId;

    /**
     * 学生姓名
     */
    private String student;

    /**
     * 提交内容
     */
    private String content;

    /**
     * 附件ID列表
     */
    private String attachmentIds;

    /**
     * 得分
     */
    private Integer score;

    /**
     * 教师反馈
     */
    private String feedback;

    /**
     * 状态：pending-待批改，graded-已批改
     */
    private String status;

    /**
     * 提交时间
     */
    private String submittedAt;

    /**
     * 批改时间
     */
    private String gradedAt;
} 