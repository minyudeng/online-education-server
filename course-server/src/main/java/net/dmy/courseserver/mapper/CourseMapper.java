package net.dmy.courseserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import net.dmy.courseserver.model.entity.Course;
import net.dmy.courseserver.model.vo.CoursePageVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 课程Mapper接口
 *
 * @author dmy
 */
@Mapper
public interface CourseMapper extends BaseMapper<Course> {

	/**
	 * 分页查询课程列表
	 * @param categoryId 分类ID
	 * @param keyword 关键字
	 * @param teacherId 教师ID
	 * @param status 课程状态
	 * @return 课程列表
	 */
	List<CoursePageVO> selectCoursePageList(@Param("categoryId") Long categoryId,
			@Param("keyword") String keyword, @Param("teacherId") Long teacherId, @Param("status") Integer status);

}