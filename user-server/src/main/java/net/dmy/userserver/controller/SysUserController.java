package net.dmy.userserver.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.annotation.RequiresPermissions;
import net.dmy.common.exception.BusinessException;
import net.dmy.common.pojo.dto.UserDTO;
import net.dmy.common.response.ApiResponse;
import net.dmy.common.response.PageResult;
import net.dmy.common.response.Result;
import net.dmy.userserver.dto.UserDetailDTO;
import net.dmy.userserver.dto.UserListDTO;
import net.dmy.userserver.dto.UserStatusDTO;
import net.dmy.userserver.dto.UserRoleDTO;
import net.dmy.userserver.entity.SysRole;
import net.dmy.userserver.service.SysUserService;
import net.dmy.userserver.service.SysRoleService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;

/**
 * 用户控制器
 *
 * @author dmy
 * @date 2025-03-29
 */
@Slf4j
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Tag(name = "用户管理", description = "用户管理接口")
public class SysUserController {

	private final SysUserService sysUserService;

	private final SysRoleService sysRoleService;

	/**
	 * 根据id查询用户
	 */
	@GetMapping("/internal/{id}")
	public Result<UserDTO> getUserById(@PathVariable Long id) {
		return Result.success(sysUserService.getUserById(id));
	}

	/**
	 * 根据用户名查询用户信息
	 * @param username 用户名
	 * @return 用户信息
	 */
	@ApiOperation(value = "根据用户名查询用户", notes = "通过用户名获取用户的详细信息")
	@GetMapping("/userName")
	@RequiresPermissions("system:user:query")
	public ApiResponse<UserDTO> getUserByUserName(
			@ApiParam(name = "userName", value = "用户名", required = true) @RequestParam String username) {
		return ApiResponse.success(sysUserService.getUserByUserName(username));
	}

	/**
	 * 根据用户名查询用户信息
	 * @param username 用户名
	 * @return 用户信息
	 */
	@ApiOperation(value = "根据用户名查询用户", notes = "通过用户名获取用户的详细信息")
	@GetMapping("/internal/userName")
	public ApiResponse<UserDTO> internalGetUserByUserName(
			@ApiParam(name = "userName", value = "用户名", required = true) @RequestParam String username) {
		return ApiResponse.success(sysUserService.getUserByUserName(username));
	}

	/**
	 * 通过UserDTO新增用户
	 * @param userDTO userDTO
	 * @return 注册结果
	 */
	@PostMapping("/save")
	@RequiresPermissions("system:user:add")
	public ApiResponse<String> saveUser(@RequestBody UserDTO userDTO) {
		try {
			sysUserService.insertUser(userDTO);
		}
		catch (Exception e) {
			throw new BusinessException(e.getMessage());
		}
		return ApiResponse.success("注册成功");
	}

	/**
	 * 注册用户
	 */
	@PostMapping("/internal/save")
	public ApiResponse<String> internalSaveUser(@RequestBody UserDTO userDTO) {
		try {
			sysUserService.insertUser(userDTO);
		}
		catch (Exception e) {
			throw new BusinessException(e.getMessage());
		}
		return ApiResponse.success("注册成功");
	}

	/**
	 * 获取用户信息
	 */
	@GetMapping("/info")
	public Result<UserDTO> getUserInfo(HttpServletRequest request) {
		return Result.success(sysUserService.getCurrentUser(request));
	}

	/**
	 * 获取用户角色列表
	 */
	@GetMapping("/internal/{userId}/roles")
	public ApiResponse<List<String>> getUserRoles(@PathVariable Long userId) {
		List<String> roles = sysUserService.getUserRoles(userId);
		return ApiResponse.success(roles);
	}

	/**
	 * 获取用户权限列表
	 */
	@GetMapping("/internal/{userId}/permissions")
	public ApiResponse<List<String>> getUserPermissions(@PathVariable Long userId) {
		List<String> permissions = sysUserService.getUserPermissions(userId);
		return ApiResponse.success(permissions);
	}

	/**
	 * 获取用户列表
	 * @param pageNum 页码
	 * @param pageSize 每页数量
	 * @param userName 用户名关键字
	 * @param status 状态
	 * @return 用户列表
	 */
	@GetMapping
	@PreAuthorize("hasAuthority('system:user:list')")
	@Operation(summary = "获取用户列表", description = "分页获取用户列表，支持按用户名和状态筛选")
	public Result<PageResult<UserListDTO>> getUserList(
			@Parameter(description = "页码") @RequestParam(defaultValue = "1") int pageNum,
			@Parameter(description = "每页数量") @RequestParam(defaultValue = "10") int pageSize,
			@Parameter(description = "用户名关键字") @RequestParam(required = false) String userName,
			@Parameter(description = "状态：0-正常，1-禁用") @RequestParam(required = false) String status) {
		PageResult<UserListDTO> result = sysUserService.getUserList(pageNum, pageSize, userName, status);
		return Result.success(result);
	}

	/**
	 * 获取用户详情
	 * @param userId 用户ID
	 * @return 用户详情
	 */
	@GetMapping("/{userId}")
	@PreAuthorize("hasAuthority('system:user:query')")
	@Operation(summary = "获取用户详情", description = "根据用户ID获取用户详细信息")
	public Result<UserDetailDTO> getUserDetail(@Parameter(description = "用户ID") @PathVariable Long userId) {
		UserDetailDTO userDetail = sysUserService.getUserDetail(userId);
		return Result.success(userDetail);
	}

	/**
	 * 修改用户状态
	 * @param userId 用户ID
	 * @param statusDTO 状态DTO
	 * @return 结果
	 */
	@PutMapping("/{userId}/status")
	@PreAuthorize("hasAuthority('system:user:edit')")
	@Operation(summary = "修改用户状态", description = "启用或禁用用户账号")
	public Result<String> changeUserStatus(@Parameter(description = "用户ID") @PathVariable Long userId,
			@RequestBody UserStatusDTO statusDTO) {
		sysUserService.changeUserStatus(userId, statusDTO.getStatus());
		return Result.success("修改成功");
	}

	/**
	 * 获取所有角色列表
	 * @return 角色列表
	 */
	@GetMapping("/roles")
	@PreAuthorize("hasAuthority('system:user:edit')")
	@Operation(summary = "获取所有角色列表", description = "获取所有可用角色")
	public Result<List<SysRole>> getAllRoles() {
		List<SysRole> roles = sysRoleService.getAllRoles();
		return Result.success(roles);
	}

	/**
	 * 获取用户角色列表
	 * @param userId 用户ID
	 * @return 用户角色列表
	 */
	@GetMapping("/{userId}/roles")
	@PreAuthorize("hasAuthority('system:user:edit')")
	@Operation(summary = "获取用户角色列表", description = "根据用户ID获取已分配的角色")
	public Result<List<SysRole>> getUserRoleList(@Parameter(description = "用户ID") @PathVariable Long userId) {
		List<SysRole> roles = sysRoleService.getRolesByUserId(userId);
		return Result.success(roles);
	}

	/**
	 * 分配用户角色
	 * @param userId 用户ID
	 * @param userRoleDTO 用户角色DTO
	 * @return 结果
	 */
	@PutMapping("/{userId}/roles")
	@PreAuthorize("hasAuthority('system:user:edit')")
	@Operation(summary = "分配用户角色", description = "为指定用户分配角色")
	public Result<String> assignUserRoles(@Parameter(description = "用户ID") @PathVariable Long userId,
			@RequestBody UserRoleDTO userRoleDTO) {

		sysUserService.assignUserRoles(userId, userRoleDTO.getRoleIds());
		return Result.success("角色分配成功");
	}

	@PutMapping("/password")
	public Result<Boolean> updatePassword(@RequestParam String newPassword, @RequestParam String oldPassword,
			HttpServletRequest request) {
		Long userId = sysUserService.getCurrentUser(request).getId();
		Boolean result = sysUserService.updatePassword(newPassword, oldPassword, userId);
		return Result.success(result);
	}

	/**
	 * 更新用户角色
	 * @param userId 用户ID
	 * @param roleInfo 角色信息
	 * @return 更新结果
	 */
	@PutMapping("/role/{userId}")
	@Operation(summary = "更新用户角色", description = "允许游客用户更新自己的角色为教师或学生")
	public Result<String> updateUserRole(
			@Parameter(description = "用户ID") @PathVariable Long userId,
			@RequestBody Map<String, Integer> roleInfo) {
		try {
			Integer roleId = roleInfo.get("roleId");
			if (roleId == null) {
				return Result.fail(400, "角色ID不能为空");
			}
			
			// 只允许将角色更新为教师或学生
			if (roleId != 2 && roleId != 3) {
				return Result.fail(400, "只能将角色更新为教师或学生");
			}
			
			// 获取用户当前角色
			List<String> currentRoles = sysUserService.getUserRoles(userId);
			
			// 检查用户是否为游客
			if (!currentRoles.contains("GUEST")) {
				return Result.fail(403, "只有游客身份才能修改角色");
			}
			
			// 更新用户角色
			List<Long> roleIds = new ArrayList<>();
			roleIds.add(Long.valueOf(roleId));
			sysUserService.assignUserRoles(userId, roleIds);
			
			return Result.success("用户角色更新成功");
		} catch (Exception e) {
			log.error("更新用户角色失败: {}", e.getMessage(), e);
			return Result.fail(500, "更新用户角色失败: " + e.getMessage());
		}
	}

}