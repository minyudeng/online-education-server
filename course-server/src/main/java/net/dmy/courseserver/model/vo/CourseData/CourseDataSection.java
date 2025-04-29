package net.dmy.courseserver.model.vo.CourseData;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author dmy
 * @date 2025−04−29
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CourseDataSection {
    private Long id;
    private String title;
    private int duration;
    private boolean isFree;
    private int resourceType;
}