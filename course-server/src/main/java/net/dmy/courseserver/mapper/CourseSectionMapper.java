package net.dmy.courseserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.dmy.courseserver.model.dto.CourseSectionDTO;
import net.dmy.courseserver.model.entity.CourseSection;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 课程小节Mapper接口
 *
 * @author dmy
 */
@Mapper
public interface CourseSectionMapper extends BaseMapper<CourseSection> {

	void updateSectionUrl(Long id, String url);
	
	/**
	 * 根据小节ID获取所属章节的索引
	 * @param sectionId 小节ID
	 * @return 章节索引（从1开始）
	 */
	Integer getChapterIndexBySectionId(@Param("sectionId") Long sectionId);
	
	/**
	 * 获取小节在当前章节中的索引
	 * @param sectionId 小节ID
	 * @return 小节索引（从1开始）
	 */
	Integer getSectionIndex(@Param("sectionId") Long sectionId);

}