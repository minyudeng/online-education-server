package net.dmy.authservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.dmy.authservice.entity.LoginLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 登录日志Mapper接口
 *
 * @author dmy
 * @date 2025-04-16
 */
@Mapper
public interface LoginLogMapper extends BaseMapper<LoginLog> {

}