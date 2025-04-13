package net.dmy.userserver.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import net.dmy.common.response.Result;
import net.dmy.userserver.dto.MenuDTO;
import net.dmy.userserver.entity.SysMenu;
import net.dmy.userserver.service.SysMenuService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 菜单管理控制器
 *
 * @author dmy
 * @date 2025-03-29
 */
@RestController
@RequestMapping("/menus")
@RequiredArgsConstructor
@Tag(name = "菜单管理", description = "菜单管理相关接口")
public class MenuController {

    private final SysMenuService sysMenuService;

    /**
     * 获取菜单列表
     *
     * @return 菜单列表
     */
    @GetMapping
    @PreAuthorize("hasAuthority('system:menu:list')")
    @Operation(summary = "获取菜单列表", description = "获取所有菜单信息")
    public Result<List<SysMenu>> getMenuList() {
        List<SysMenu> menus = sysMenuService.getAllMenus();
        return Result.success(menus);
    }

    /**
     * 获取菜单详情
     *
     * @param menuId 菜单ID
     * @return 菜单详情
     */
    @GetMapping("/{menuId}")
    @PreAuthorize("hasAuthority('system:menu:query')")
    @Operation(summary = "获取菜单详情", description = "根据菜单ID获取菜单详细信息")
    public Result<SysMenu> getMenuDetail(
            @Parameter(description = "菜单ID") @PathVariable Long menuId) {
        SysMenu menu = sysMenuService.getMenuById(menuId);
        return Result.success(menu);
    }

    /**
     * 添加菜单
     *
     * @param menu 菜单信息
     * @return 添加结果
     */
    @PostMapping
    @PreAuthorize("hasAuthority('system:menu:add')")
    @Operation(summary = "添加菜单", description = "添加新菜单")
    public Result<String> addMenu(@Valid @RequestBody MenuDTO menu) {
        sysMenuService.addMenu(menu);
        return Result.success("添加成功");
    }

    /**
     * 修改菜单
     *
     * @param menuId 菜单ID
     * @param menu   菜单信息
     * @return 修改结果
     */
    @PutMapping("/{menuId}")
    @PreAuthorize("hasAuthority('system:menu:edit')")
    @Operation(summary = "修改菜单", description = "修改菜单信息")
    public Result<String> updateMenu(
            @Parameter(description = "菜单ID") @PathVariable Long menuId,
            @Valid @RequestBody MenuDTO menu) {
        menu.setId(menuId);
        sysMenuService.updateMenu(menu);
        return Result.success("修改成功");
    }

    /**
     * 删除菜单
     *
     * @param menuId 菜单ID
     * @return 删除结果
     */
    @DeleteMapping("/{menuId}")
    @PreAuthorize("hasAuthority('system:menu:delete')")
    @Operation(summary = "删除菜单", description = "删除指定的菜单")
    public Result<String> deleteMenu(
            @Parameter(description = "菜单ID") @PathVariable Long menuId) {
        sysMenuService.deleteMenu(menuId);
        return Result.success("删除成功");
    }

    /**
     * 修改菜单状态
     *
     * @param menuId 菜单ID
     * @param status 状态值
     * @return 结果
     */
    @PutMapping("/{menuId}/status")
    @PreAuthorize("hasAuthority('system:menu:edit')")
    @Operation(summary = "修改菜单状态", description = "启用或禁用菜单")
    public Result<String> changeMenuStatus(
            @Parameter(description = "菜单ID") @PathVariable Long menuId,
            @Parameter(description = "状态：0-正常，1-禁用") @RequestBody SysMenu menu) {
        sysMenuService.changeMenuStatus(menuId, menu.getStatus());
        return Result.success("修改成功");
    }
}