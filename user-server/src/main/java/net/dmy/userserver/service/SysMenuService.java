package net.dmy.userserver.service;

import net.dmy.userserver.dto.MenuDTO;
import net.dmy.userserver.entity.SysMenu;

import java.util.List;

/**
 * 菜单服务接口
 *
 * @author dmy
 * @date 2025-03-29
 */
public interface SysMenuService {

    /**
     * 获取所有菜单
     *
     * @return 菜单列表
     */
    List<SysMenu> getAllMenus();

    /**
     * 根据ID获取菜单详情
     *
     * @param menuId 菜单ID
     * @return 菜单详情
     */
    SysMenu getMenuById(Long menuId);

    /**
     * 添加菜单
     *
     * @param menu 菜单信息
     */
    void addMenu(MenuDTO menu);

    /**
     * 更新菜单
     *
     * @param menu 菜单信息
     */
    void updateMenu(MenuDTO menu);

    /**
     * 删除菜单
     *
     * @param menuId 菜单ID
     */
    void deleteMenu(Long menuId);

    /**
     * 修改菜单状态
     *
     * @param menuId 菜单ID
     * @param status 状态
     */
    void changeMenuStatus(Long menuId, Long status);
}