package net.dmy.courseserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.dmy.courseserver.model.dto.CourseSectionDTO;
import net.dmy.courseserver.model.entity.CourseSection;
import org.apache.ibatis.annotations.Mapper;

/**
 * 课程小节Mapper接口
 *
 * @author dmy
 */
@Mapper
public interface CourseSectionMapper extends BaseMapper<CourseSection> {

    void updateSectionUrl(Long id, String url);
}