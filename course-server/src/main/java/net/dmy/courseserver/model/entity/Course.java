package net.dmy.courseserver.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 课程实体类
 * 
 * @author dmy
 */
@Data
@TableName("t_course")
public class Course {
    
    /**
     * 课程ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 课程标题
     */
    private String title;
    
    /**
     * 课程描述
     */
    private String description;
    
    /**
     * 课程封面URL
     */
    private String coverUrl;
    
    /**
     * 课程价格
     */
    private BigDecimal price;
    
    /**
     * 课程状态：0-草稿，1-已发布，2-已下架
     */
    private Integer status;
    
    /**
     * 教师ID
     */
    private Long teacherId;
    
    /**
     * 教师姓名
     */
    private String teacherName;
    
    /**
     * 课程分类ID
     */
    private Long categoryId;
    
    /**
     * 学习人数
     */
    private Integer learningCount;
    
    /**
     * 课程总时长(分钟)
     */
    private Integer duration;
    
    /**
     * 难度级别：1-入门，2-初级，3-中级，4-高级
     */
    private Integer level;
    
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