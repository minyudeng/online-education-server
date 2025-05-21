package net.dmy.analyticsserver.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 课程知识点关联实体
 */
@Data
@TableName("course_knowledge")
public class CourseKnowledge {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 课程ID
     */
    private Long courseId;
    
    /**
     * 知识点ID
     */
    private Long knowledgeId;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
} 