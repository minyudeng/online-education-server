package net.dmy.userserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import net.dmy.userserver.entity.SysRoleMenu;
import net.dmy.userserver.mapper.SysRoleMenuMapper;
import net.dmy.userserver.service.SysRoleMenuService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色菜单服务实现类
 *
 * @author dmy
 * @date 2025-04-15
 */
@Service
@RequiredArgsConstructor
public class SysRoleMenuServiceImpl implements SysRoleMenuService {

    private final SysRoleMenuMapper sysRoleMenuMapper;

    /**
     * 根据角色ID获取菜单ID列表
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    @Override
    public List<Long> getMenuIdsByRoleId(Long roleId) {
        LambdaQueryWrapper<SysRoleMenu> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysRoleMenu::getRid, roleId);
        List<SysRoleMenu> roleMenus = sysRoleMenuMapper.selectList(queryWrapper);
        
        return roleMenus.stream()
                .map(SysRoleMenu::getMid)
                .collect(Collectors.toList());
    }

    /**
     * 更新角色菜单关联
     * @param roleId 角色ID
     * @param menuIds 菜单ID列表
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRoleMenus(Long roleId, List<Long> menuIds) {
        // 先删除原有的关联
        LambdaQueryWrapper<SysRoleMenu> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysRoleMenu::getRid, roleId);
        sysRoleMenuMapper.delete(queryWrapper);
        
        // 如果菜单ID列表为空，则只删除不新增
        if (menuIds == null || menuIds.isEmpty()) {
            return;
        }
        
        // 批量新增角色菜单关联
        List<SysRoleMenu> roleMenus = new ArrayList<>();
        for (Long menuId : menuIds) {
            SysRoleMenu roleMenu = new SysRoleMenu();
            roleMenu.setRid(roleId);
            roleMenu.setMid(menuId);
            roleMenus.add(roleMenu);
        }
        
        // 批量插入
        for (SysRoleMenu roleMenu : roleMenus) {
            sysRoleMenuMapper.insert(roleMenu);
        }
    }
}