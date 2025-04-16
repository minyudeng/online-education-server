package net.dmy.userserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.dmy.userserver.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @author dmy
 * @date 2025−04−01
 */
@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {

	List<SysRole> selectRolesByUserId(Long userId);

    List<SysRole> selectAllRoles();
}