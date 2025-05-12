package net.dmy.recommendserver.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 课程实体类
 */
@Data
public class Course {
    private Long id;
    private String title;
    private String description;
    private String coverUrl;
    private BigDecimal price;
    private Integer status;
    private Long teacherId;
    private Long categoryId;
    private Integer learningCount;
    private Integer duration;
    private Integer level;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer isDeleted;
} 