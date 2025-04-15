package net.dmy.authservice.feign;

import java.util.List;

import net.dmy.common.pojo.dto.UserDTO;
import net.dmy.common.response.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 用户服务Feign客户端
 *
 * @author dmy
 * @date 2025−03−28
 */
@FeignClient(name = "user-server", path = "/user/internal")
public interface UserFeign {

	/**
	 * 根据用户名获取用户信息
	 */
	@GetMapping("/userName")
	ApiResponse<UserDTO> getUserByUserName(@RequestParam String username);

	/**
	 * 保存用户信息
	 */
	@PostMapping("/save")
	ApiResponse<Void> saveUser(@RequestBody UserDTO userDTO);

	/**
	 * 获取用户角色列表
	 */
	@GetMapping("/{userId}/roles")
	ApiResponse<List<String>> getUserRoles(@PathVariable Long userId);

	/**
	 * 获取用户权限列表
	 */
	@GetMapping("/{userId}/permissions")
	ApiResponse<List<String>> getUserPermissions(@PathVariable Long userId);

}