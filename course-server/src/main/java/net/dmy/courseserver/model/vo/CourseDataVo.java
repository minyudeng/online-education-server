package net.dmy.courseserver.model.vo;

import com.alibaba.fastjson2.annotation.JSONField;
import lombok.Data;
import net.dmy.courseserver.model.vo.CourseData.CourseDataChapter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author dmy
 * @date 2025−04−29
 */
@Data
public class CourseDataVo {

	private Long id;

	private String title;

	private String description;

	private int status;

	private int studentCount;

	/**
	 * 课程分类ID
	 */
	private Long categoryId;

	private BigDecimal price;

	private int level;

	@JSONField(format = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime lastUpdated;

	private String coverImage;

	private List<CourseDataChapter> chapters;

}