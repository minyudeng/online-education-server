package net.dmy.authservice.controller;

import io.seata.spring.annotation.GlobalTransactional;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.dmy.authservice.dto.CaptchaRequestDTO;
import net.dmy.authservice.dto.LoginRequestDTO;
import net.dmy.authservice.dto.LoginResponseDTO;
import net.dmy.authservice.dto.RegisterRequestDTO;
import net.dmy.authservice.service.AuthService;
import net.dmy.authservice.service.CaptchaService;
import net.dmy.common.response.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

/**
 * 处理用户注册、登录、退出登录等认证相关请求
 *
 * @author dmy &#064;date 2025-03-29
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "认证服务", description = "提供用户登录、注册、注销等认证功能")
public class AuthController {

	private static final Logger log = LoggerFactory.getLogger(AuthController.class);

	private final AuthService authService;

	private final CaptchaService captchaService;

	/**
	 * 用户登录接口
	 * @param loginRequest 登录请求参数
	 * @return 包含用户信息和令牌的登录响应
	 */
	@PostMapping("/login")
	@Operation(summary = "用户登录", description = "验证用户凭据并返回JWT令牌")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "登录成功"),
			@ApiResponse(responseCode = "401", description = "用户名或密码错误"),
			@ApiResponse(responseCode = "400", description = "请求参数有误") })
	public Result<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO loginRequest) {
		log.info("用户登录请求: {}", loginRequest.getUserName());
		LoginResponseDTO loginResponse = authService.login(loginRequest);
		return Result.success(loginResponse);
	}

	/**
	 * 用户注册接口
	 * @param registerRequest 注册请求参数
	 * @return 注册结果
	 */
	@PostMapping("/register")
	@Operation(summary = "用户注册", description = "创建新用户账号")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "注册成功"),
			@ApiResponse(responseCode = "400", description = "请求参数有误"),
			@ApiResponse(responseCode = "409", description = "用户名已存在") })
	@GlobalTransactional
	public Result<String> register(@Valid @RequestBody RegisterRequestDTO registerRequest) {
		log.info("用户注册请求: {}", registerRequest.getUserName());
		authService.register(registerRequest);
		return Result.success("注册成功");
	}

	/**
	 * 发送验证码接口
	 * @param captchaRequest 验证码请求参数
	 * @return 发送结果
	 */
	@PostMapping("/captcha")
	@Operation(summary = "发送验证码", description = "发送验证码到指定邮箱")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "发送成功"),
			@ApiResponse(responseCode = "400", description = "请求参数有误") })
	public Result<String> sendCaptcha(@Valid @RequestBody CaptchaRequestDTO captchaRequest) {
		log.info("发送验证码请求: {}, 操作类型: {}", captchaRequest.getEmail(), captchaRequest.getOperation());
		captchaService.sendEmailCaptcha(captchaRequest.getEmail(), captchaRequest.getOperation());
		return Result.success("验证码已发送，请注意查收");
	}

	/**
	 * 用户登出接口
	 * @return 登出结果
	 */
	@PostMapping("/logout")
	@Operation(summary = "用户登出", description = "使当前用户的令牌失效")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "登出成功") })
	public Result<String> logout() {
		// 获取当前用户信息
		String username = authService.getCurrentUsername();
		log.info("用户登出请求: {}", username);

		// 调用登出服务
		authService.logout();

		return Result.success("登出成功");
	}

}