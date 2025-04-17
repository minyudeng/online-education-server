package net.dmy.userserver.service;

import java.util.List;

/**
 * 角色菜单服务接口
 *
 * @author dmy
 * @date 2025-04-15
 */
public interface SysRoleMenuService {

    /**
     * 根据角色ID获取菜单ID列表
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    List<Long> getMenuIdsByRoleId(Long roleId);

    /**
     * 更新角色菜单关联
     * @param roleId 角色ID
     * @param menuIds 菜单ID列表
     */
    void updateRoleMenus(Long roleId, List<Long> menuIds);
}