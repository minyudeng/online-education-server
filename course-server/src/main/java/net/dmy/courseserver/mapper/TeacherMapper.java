package net.dmy.courseserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.dmy.courseserver.model.entity.Teacher;
import org.apache.ibatis.annotations.Mapper;

/**
 * 教师Mapper接口
 *
 * @author dmy
 */
@Mapper
public interface TeacherMapper extends BaseMapper<Teacher> {

    Teacher getByUserId(Long userId);
} 