package net.dmy.courseserver.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 课程讨论区实体类
 * 
 * @author dmy
 */
@Data
@TableName("course_discussion")
public class CourseDiscussion {
    
    /**
     * 讨论ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 课程ID
     */
    private Long courseId;
    
    /**
     * 小节ID，NULL表示课程通用讨论
     */
    private Long sectionId;
    
    /**
     * 发起人ID
     */
    private Long userId;
    
    /**
     * 讨论标题
     */
    private String title;
    
    /**
     * 讨论内容
     */
    private String content;
    
    /**
     * 是否置顶：0-否，1-是
     */
    private Integer isPinned;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
    /**
     * 是否删除：0-否，1-是
     */
    @TableLogic
    private Integer isDeleted;
} 