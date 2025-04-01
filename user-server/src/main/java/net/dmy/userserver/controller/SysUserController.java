package net.dmy.userserver.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import net.dmy.common.exception.BusinessException;
import net.dmy.common.pojo.dto.UserDTO;
import net.dmy.common.response.ApiResponse;
import net.dmy.userserver.entity.SysUser;
import net.dmy.userserver.service.SysUserService;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import java.util.Date;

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
	public ApiResponse getUserByUserName(
			@ApiParam(name = "userName", value = "用户名", required = true) @RequestParam String username) {
		return ApiResponse.success(sysUserService.getUserByUserName(username));
	}

	/**
	 * 通过UserDTO新增用户
	 * @param userDTO userDTO
	 * @return 注册结果
	 */
	@PostMapping("/save")
	public ApiResponse saveUser(@RequestBody UserDTO userDTO) {
		try {
			sysUserService.insertUser(userDTO);
		}
		catch (Exception e) {
			throw new BusinessException(e.getMessage());
		}
		return ApiResponse.success("注册成功");
	}

}