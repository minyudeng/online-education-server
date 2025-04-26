package net.dmy.courseserver.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 作业提交实体类
 * 
 * @author dmy
 */
@Data
@TableName("assignment_submission")
public class AssignmentSubmission {
    
    /**
     * 提交ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 作业ID
     */
    private Long assignmentId;
    
    /**
     * 学生ID
     */
    private Long userId;
    
    /**
     * 提交内容
     */
    private String content;
    
    /**
     * 附件ID，多个用逗号分隔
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
     * 状态：0-已提交未批改，1-已批改
     */
    private Integer status;
    
    /**
     * 提交时间
     */
    private LocalDateTime submitTime;
    
    /**
     * 批改时间
     */
    private LocalDateTime gradeTime;
} 