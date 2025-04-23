package net.dmy.courseserver.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 课程小节实体类
 * 
 * @author dmy
 */
@Data
@TableName("t_course_section")
public class CourseSection {
    
    /**
     * 小节ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 课程ID
     */
    private Long courseId;
    
    /**
     * 章节ID
     */
    private Long chapterId;
    
    /**
     * 小节标题
     */
    private String title;
    
    /**
     * 小节描述
     */
    private String description;
    
    /**
     * 视频URL
     */
    private String videoUrl;
    
    /**
     * 视频时长(秒)
     */
    private Integer duration;
    
    /**
     * 是否免费：0-否，1-是
     */
    private Integer isFree;
    
    /**
     * 资源类型：1-视频，2-文档，3-图片，4-其他
     */
    private Integer resourceType;
    
    /**
     * 排序字段
     */
    private Integer sort;
    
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