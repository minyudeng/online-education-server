package net.dmy.userserver.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import net.dmy.common.response.Result;
import net.dmy.userserver.dto.RoleMenuDTO;
import net.dmy.userserver.entity.SysMenu;
import net.dmy.userserver.entity.SysRole;
import net.dmy.userserver.service.SysRoleMenuService;
import net.dmy.userserver.service.SysRoleService;
import net.dmy.userserver.service.SysMenuService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色菜单管理控制器
 *
 * @author dmy
 * @date 2025-04-15
 */
@RestController
@RequestMapping("/user/role-menu")
@RequiredArgsConstructor
@Tag(name = "角色菜单管理", description = "角色菜单分配相关接口")
public class RoleMenuController {

    private final SysRoleService sysRoleService;
    private final SysMenuService sysMenuService;
    private final SysRoleMenuService sysRoleMenuService;

    /**
     * 获取所有角色列表
     * @return 角色列表
     */
    @GetMapping("/roles")
    @PreAuthorize("hasAuthority('system:role:list')")
    @Operation(summary = "获取角色列表", description = "获取所有角色信息")
    public Result<List<SysRole>> getRoleList() {
        List<SysRole> roles = sysRoleService.getAllRoles();
        return Result.success(roles);
    }

    /**
     * 获取所有菜单列表
     * @return 菜单列表
     */
    @GetMapping("/menus")
    @PreAuthorize("hasAuthority('system:menu:list')")
    @Operation(summary = "获取菜单列表", description = "获取所有菜单信息")
    public Result<List<SysMenu>> getMenuList() {
        List<SysMenu> menus = sysMenuService.getAllMenus();
        return Result.success(menus);
    }

    /**
     * 根据角色ID获取已分配的菜单ID列表
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    @GetMapping("/role/{roleId}/menus")
    @PreAuthorize("hasAuthority('system:role:query')")
    @Operation(summary = "获取角色菜单", description = "根据角色ID获取已分配的菜单列表")
    public Result<List<Long>> getRoleMenus(@Parameter(description = "角色ID") @PathVariable Long roleId) {
        List<Long> menuIds = sysRoleMenuService.getMenuIdsByRoleId(roleId);
        return Result.success(menuIds);
    }

    /**
     * 为角色分配菜单
     * @param roleId 角色ID
     * @param roleMenuDTO 角色菜单信息
     * @return 分配结果
     */
    @PutMapping("/role/{roleId}/menus")
    @PreAuthorize("hasAuthority('system:role:edit')")
    @Operation(summary = "分配角色菜单", description = "为指定角色分配菜单权限")
    public Result<String> assignRoleMenus(
            @Parameter(description = "角色ID") @PathVariable Long roleId,
            @RequestBody RoleMenuDTO roleMenuDTO) {
        sysRoleMenuService.updateRoleMenus(roleId, roleMenuDTO.getMenuIds());
        return Result.success("分配成功");
    }
}