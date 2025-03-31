package net.dmy.authservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 用户登录请求DTO 用于接收前端发送的登录请求数据
 *
 * @author dmy
 * @date 2025-03-29
 */
@Data
@Schema(description = "登录请求数据")
public class LoginRequestDTO {

	/**
	 * 用户名/手机号/邮箱
	 */
	@NotBlank(message = "用户名不能为空")
	@Schema(description = "用户名/手机号/邮箱")
	private String username;

	/**
	 * 密码
	 */
	@NotBlank(message = "密码不能为空")
	@Schema(description = "密码")
	private String password;

	/**
	 * 验证码（可选）
	 */
	@Schema(description = "验证码")
	private String captcha;

	/**
	 * 记住我
	 */
	@Schema(description = "记住我")
	private Boolean rememberMe = false;

}