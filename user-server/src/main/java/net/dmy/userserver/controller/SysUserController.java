package net.dmy.userserver.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import net.dmy.common.annotation.RequiresPermissions;
import net.dmy.common.exception.BusinessException;
import net.dmy.common.pojo.dto.UserDTO;
import net.dmy.common.response.ApiResponse;
import net.dmy.userserver.service.SysUserService;
import org.springframework.web.bind.annotation.*;


import java.util.List;

/**
 * 系统用户控制器 提供用户信息查询、用户管理等功能
 *
 * @author dmy
 * @date 2025-03-29
 */
@Api(tags = "用户管理接口")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class SysUserController {

	private final SysUserService sysUserService;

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
	 * 通过UserDTO新增用户
	 * @param userDTO userDTO
	 * @return 注册结果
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
	public ApiResponse<UserDTO> getUserInfo() {
		return ApiResponse.success(sysUserService.getCurrentUser());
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

}