package net.dmy.userserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.userserver.dto.MenuDTO;
import net.dmy.userserver.entity.SysMenu;
import net.dmy.userserver.entity.SysRoleMenu;
import net.dmy.userserver.mapper.SysMenuMapper;
import net.dmy.userserver.mapper.SysRoleMenuMapper;
import net.dmy.userserver.service.SysMenuService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 菜单服务实现类
 *
 * @author dmy
 * @date 2025-03-29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysMenuServiceImpl implements SysMenuService {

    private final SysMenuMapper sysMenuMapper;
    private final SysRoleMenuMapper sysRoleMenuMapper;

    @Override
    public List<SysMenu> getAllMenus() {
        // 查询所有菜单，并按照排序字段升序排序
        LambdaQueryWrapper<SysMenu> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(SysMenu::getOrderNum);
        return sysMenuMapper.selectList(queryWrapper);
    }

    @Override
    public SysMenu getMenuById(Long menuId) {
        return sysMenuMapper.selectById(menuId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addMenu(MenuDTO menuDTO) {
        SysMenu menu = new SysMenu();
        BeanUtils.copyProperties(menuDTO, menu);

        // 设置创建时间
        menu.setCreateTime(Timestamp.valueOf(LocalDateTime.now()));
        
        // TODO: 根据SpringSecurity上下文获取当前用户ID设置创建者
        menu.setCreateBy(1L); // 临时设置为1，表示系统管理员
        
        sysMenuMapper.insert(menu);
        log.info("添加菜单成功，菜单ID: {}", menu.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMenu(MenuDTO menuDTO) {
        // 检查菜单是否存在
        SysMenu existMenu = sysMenuMapper.selectById(menuDTO.getId());
        if (existMenu == null) {
            throw new RuntimeException("菜单不存在");
        }
        
        SysMenu menu = new SysMenu();
        BeanUtils.copyProperties(menuDTO, menu);
        
        // 设置更新时间
        menu.setUpdateTime(Timestamp.valueOf(LocalDateTime.now()));
        
        // TODO: 根据SpringSecurity上下文获取当前用户ID设置更新者
        menu.setUpdateBy(1L); // 临时设置为1，表示系统管理员
        
        sysMenuMapper.updateById(menu);
        log.info("更新菜单成功，菜单ID: {}", menu.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMenu(Long menuId) {
        // 查询是否有子菜单
        LambdaQueryWrapper<SysMenu> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysMenu::getParentId, menuId);
        long count = sysMenuMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new RuntimeException("存在子菜单，不能删除");
        }
        
        // 查询菜单是否已分配角色
        LambdaQueryWrapper<SysRoleMenu> roleMenuQueryWrapper = new LambdaQueryWrapper<>();
        roleMenuQueryWrapper.eq(SysRoleMenu::getMid, menuId);
        long roleMenuCount = sysRoleMenuMapper.selectCount(roleMenuQueryWrapper);
        if (roleMenuCount > 0) {
            throw new RuntimeException("菜单已分配角色，不能删除");
        }
        
        // 删除菜单
        sysMenuMapper.deleteById(menuId);
        log.info("删除菜单成功，菜单ID: {}", menuId);
    }

    @Override
    public void changeMenuStatus(Long menuId, Long status) {
        // 检查菜单是否存在
        SysMenu existMenu = sysMenuMapper.selectById(menuId);
        if (existMenu == null) {
            throw new RuntimeException("菜单不存在");
        }
        
        // 修改状态
        SysMenu menu = new SysMenu();
        menu.setId(menuId);
        menu.setStatus(status);
        
        // 设置更新时间
        menu.setUpdateTime(Timestamp.valueOf(LocalDateTime.now()));
        
        // TODO: 根据SpringSecurity上下文获取当前用户ID设置更新者
        menu.setUpdateBy(1L); // 临时设置为1，表示系统管理员
        
        sysMenuMapper.updateById(menu);
        log.info("修改菜单状态成功，菜单ID: {}, 状态: {}", menuId, status);
    }
}