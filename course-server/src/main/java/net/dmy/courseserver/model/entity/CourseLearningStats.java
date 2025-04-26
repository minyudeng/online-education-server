package net.dmy.courseserver.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 课程学习统计实体类
 * 
 * @author dmy
 */
@Data
@TableName("course_learning_stat")
public class CourseLearningStats {
    
    /**
     * 统计ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 课程ID
     */
    private Long courseId;
    
    /**
     * 学生ID
     */
    private Long userId;
    
    /**
     * 总小节数
     */
    private Integer totalSections;
    
    /**
     * 已完成小节数
     */
    private Integer completedSections;
    
    /**
     * 总时长(分钟)
     */
    private Integer totalDuration;
    
    /**
     * 已学习时长(分钟)
     */
    private Integer learnedDuration;
    
    /**
     * 总体进度百分比(0-100)
     */
    private Integer overallProgress;
    
    /**
     * 最后学习时间
     */
    private LocalDateTime lastLearnTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
} 