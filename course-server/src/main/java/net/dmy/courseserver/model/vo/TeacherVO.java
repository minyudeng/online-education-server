package net.dmy.courseserver.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author dmy
 * @date 2025−05−09
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherVO {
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
     * 教师评分(1-5)
     */
    private Float rating;

    private String avatar;

    private Integer courseCount;

    private Integer studentCount;


}