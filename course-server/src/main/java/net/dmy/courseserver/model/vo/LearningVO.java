package net.dmy.courseserver.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author dmy
 * @date 2025−05−10
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LearningVO {
    // 主键id
    private Long id;
    
    // 课程相关
    private Integer courseId;

    private String courseName;

    private String description;

    private String courseCover;

    // 教师
    private String teacherName;

    // 学习进度
    /**
     * 上次学习时间，如：6小时前，3天前
     */
    private String lastLearn;

    /**
     * 上次学习进度 如:第1章-第2节
     */
    private String lastLearnProgress;
}