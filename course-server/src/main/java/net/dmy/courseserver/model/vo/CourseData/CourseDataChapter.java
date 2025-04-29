package net.dmy.courseserver.model.vo.CourseData;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author dmy
 * @date 2025−04−29
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CourseDataChapter {
    private Long id;
    private String title;
    private List<CourseDataSection> sections;
}