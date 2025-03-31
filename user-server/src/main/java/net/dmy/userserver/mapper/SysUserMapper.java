package net.dmy.userserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.dmy.userserver.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统用户数据访问接口
 * 提供对用户表的CRUD操作
 *
 * @author dmy
 * @date 2025-03-29
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

}