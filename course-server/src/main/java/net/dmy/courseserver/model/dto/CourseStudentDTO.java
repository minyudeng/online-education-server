package net.dmy.courseserver.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 课程学生信息DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseStudentDTO {
    
    /**
     * 学生ID
     */
    private Long id;
    
    /**
     * 学生姓名
     */
    private String name;
    
    /**
     * 学生邮箱
     */
    private String email;
    
    /**
     * 学习进度(百分比)
     */
    private Integer progress;
    
    /**
     * 加入课程时间
     */
    private LocalDateTime joinDate;
    
    /**
     * 格式化后的加入时间
     */
    private String joinDateFormatted;
}