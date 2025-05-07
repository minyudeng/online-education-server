package net.dmy.courseserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.dmy.courseserver.model.entity.CourseAssignment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 课程作业Mapper接口
 *
 * @author dmy
 */
@Mapper
public interface CourseAssignmentMapper extends BaseMapper<CourseAssignment> {

}