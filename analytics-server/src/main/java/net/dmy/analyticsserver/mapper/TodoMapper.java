package net.dmy.analyticsserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.dmy.common.pojo.entity.Todo;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author dmy
 */
@Mapper
public interface TodoMapper extends BaseMapper<Todo> {

}