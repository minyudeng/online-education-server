package net.dmy.courseserver.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 学习进度实体类
 * 
 * @author dmy
 */
@Data
@TableName("learning_progress")
public class LearningProgress {
    
    /**
     * 进度ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 学生ID
     */
    private Long userId;
    
    /**
     * 课程ID
     */
    private Long courseId;
    
    /**
     * 小节ID
     */
    private Long sectionId;
    
    /**
     * 进度百分比(0-100)
     */
    private Integer progress;
    
    /**
     * 状态：0-未开始，1-学习中，2-已完成
     */
    private Integer status;
    
    /**
     * 最后观看位置(秒)
     */
    private Integer lastPosition;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
} 