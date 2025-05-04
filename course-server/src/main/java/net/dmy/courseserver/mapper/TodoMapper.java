package net.dmy.courseserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.dmy.common.pojo.entity.Todo;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author dmy
 * @date 2025−05−04
 */
@Mapper
public interface TodoMapper extends BaseMapper<Todo> {

}