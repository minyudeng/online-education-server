package net.dmy.authservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 登录响应DTO 用于向前端返回登录成功后的用户信息和令牌
 *
 * @author dmy
 * @date 2025-03-29
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "登录响应数据")
public class LoginResponseDTO {

	/**
	 * 用户ID
	 */
	@Schema(description = "用户ID")
	private Long userId;

	/**
	 * 用户名
	 */
	@Schema(description = "用户名")
	private String userName;

	/**
	 * 昵称
	 */
	@Schema(description = "昵称")
	private String nickName;

	/**
	 * 头像
	 */
	@Schema(description = "头像")
	private String avatar;

	/**
	 * 认证令牌
	 */
	@Schema(description = "认证令牌")
	private String token;

	/**
	 * 令牌类型
	 */
	@Schema(description = "令牌类型")
	private String tokenType = "Bearer";

	/**
	 * 令牌过期时间(秒)
	 */
	@Schema(description = "令牌过期时间(秒)")
	private Long expiresIn;

	/**
	 * 用户角色列表
	 */
	@Schema(description = "用户角色列表")
	private List<String> roles;

	/**
	 * 用户权限列表
	 */
	@Schema(description = "用户权限列表")
	private List<String> permissions;

}