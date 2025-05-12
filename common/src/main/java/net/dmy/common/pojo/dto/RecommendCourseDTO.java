package net.dmy.common.pojo.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 课程数据传输对象
 * @author dmy
 */
@Data
public class RecommendCourseDTO {
    private Long id;
    private String title;
    private String description;
    private String coverUrl;
    private BigDecimal price;
    private Integer level;
    private Integer learningCount;
    // 相似度得分
    private Double similarity;
} 