package net.dmy.courseserver.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 教师实体类
 * 
 * @author dmy
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("teacher")
public class Teacher {
    
    /**
     * 教师ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 关联的用户ID
     */
    private Long userId;
    
    /**
     * 教师姓名
     */
    private String name;
    
    /**
     * 职称：1-助教，2-讲师，3-副教授，4-教授
     */
    private Integer title;
    
    /**
     * 教师简介
     */
    private String introduction;
    
    /**
     * 教学经验(年)
     */
    private Integer experience;
    
    /**
     * 专业领域
     */
    private String expertise;
    
    /**
     * 教师评分(1-5)
     */
    private Float rating;
    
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