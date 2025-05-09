package net.dmy.courseserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.dmy.courseserver.model.entity.CourseCategory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 课程分类Mapper接口
 *
 * @author dmy
 */
@Mapper
public interface CourseCategoryMapper extends BaseMapper<CourseCategory> {

}