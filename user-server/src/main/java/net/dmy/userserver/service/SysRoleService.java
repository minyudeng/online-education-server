package net.dmy.userserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import net.dmy.userserver.entity.SysRole;

import java.util.List;

/**
 * 系统角色服务接口
 *
 * @author dmy
 * @date 2025-04-01
 */
public interface SysRoleService extends IService<SysRole> {

    /**
     * 获取所有角色
     * @return 角色列表
     */
    List<SysRole> getAllRoles();

    /**
     * 根据用户ID获取角色列表
     * @param userId 用户ID
     * @return 角色列表
     */
    List<SysRole> getRolesByUserId(Long userId);
} 