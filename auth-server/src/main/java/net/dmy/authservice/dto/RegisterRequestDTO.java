package net.dmy.authservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 用户注册请求DTO 用于接收前端发送的注册请求数据
 *
 * @author dmy
 * @date 2025-03-29
 */
@Data
@Schema(description = "注册请求数据")
public class RegisterRequestDTO {

	/**
	 * 用户名
	 */
	@NotBlank(message = "用户名不能为空")
	@Size(min = 4, max = 20, message = "用户名长度必须在4-20个字符之间")
	@Schema(description = "用户名")
	private String userName;

	/**
	 * 昵称
	 */
	@NotBlank(message = "昵称不能为空")
	@Schema(description = "昵称")
	private String nickName;

	/**
	 * 密码
	 */
	@NotBlank(message = "密码不能为空")
	@Size(min = 6, max = 20, message = "密码长度必须在6-20个字符之间")
	@Schema(description = "密码")
	@Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[A-Za-z\\d@#$%^&+=]{6,20}$",
			message = "密码必须包含大小写字母和数字，可包含@#$%^&+=")
	private String password;

	/**
	 * 确认密码
	 */
	@NotBlank(message = "确认密码不能为空")
	@Schema(description = "确认密码", required = true)
	private String confirmPassword;

	/**
	 * 邮箱
	 */
	@Email(message = "邮箱格式不正确")
	@Schema(description = "邮箱")
	private String email;

	/**
	 * 手机号
	 */
	@Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
	@Schema(description = "手机号")
	private String phoneNumber;

	/**
	 * 验证码
	 */
	@Schema(description = "验证码")
	private String captcha;

}