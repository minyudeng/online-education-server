package net.dmy.courseserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.dmy.courseserver.model.entity.CourseEnrollment;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author dmy
 * @date 2025−05−06
 */

@Mapper
public interface CourseEnrollmentMapper extends BaseMapper<CourseEnrollment> {

}