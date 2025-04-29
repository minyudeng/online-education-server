package net.dmy.authservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.authservice.dto.LoginRequestDTO;
import net.dmy.authservice.dto.LoginResponseDTO;
import net.dmy.authservice.dto.RegisterRequestDTO;
import net.dmy.authservice.feign.UserFeign;
import net.dmy.authservice.security.JwtUserDetails;
import net.dmy.authservice.service.AuthService;
import net.dmy.authservice.service.CaptchaService;
import net.dmy.authservice.service.LoginLogService;
import net.dmy.common.exception.BusinessException;
import net.dmy.common.pojo.dto.UserDTO;
import net.dmy.common.response.ApiResponse;
import net.dmy.common.utils.JwtUtil;
import net.dmy.common.utils.RedisTokenManager;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.util.stream.Collectors;

/**
 * 认证服务实现 实现认证相关的业务逻辑
 *
 * @author dmy
 * @date 2025-03-29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

	private final JwtUtil jwtUtil;

	private final AuthenticationManager authenticationManager;

	private final RedisTokenManager redisTokenManager;

	private final UserFeign userFeign;

	private final CaptchaService captchaService;

	private final LoginLogService loginLogService;

	/**
	 * 从请求头中获取Token
	 * @return 获取到的Token，如果没有则返回null
	 */
	private String getTokenFromRequest() {
		ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
		if (attributes == null) {
			return null;
		}

		HttpServletRequest request = attributes.getRequest();
		String bearerToken = request.getHeader("Authorization");

		if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
			return bearerToken.substring(7);
		}

		return null;
	}

	/**
	 * 用户登录 认证用户凭据，生成JWT令牌并保存到Redis
	 * @param loginRequest 登录请求
	 * @return 登录响应，包含用户信息和令牌
	 */
	@Override
	public LoginResponseDTO login(LoginRequestDTO loginRequest) {
		try {
			Authentication authentication = authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(loginRequest.getUserName(), loginRequest.getPassword()));
			// 设置认证信息到上下文
			SecurityContextHolder.getContext().setAuthentication(authentication);
			// 获取用户详情
			JwtUserDetails userDetails = (JwtUserDetails) authentication.getPrincipal();

			// 生成JWT令牌，包含角色和权限信息
			String token = jwtUtil.generateToken(userDetails.getUid(), userDetails.getUsername(),
					userDetails.getRoles(), userDetails.getPermissions());

			// 存储令牌到Redis
			redisTokenManager.storeToken(userDetails.getUid(), token, jwtUtil.getExpiration());

			// 保存登录日志
			loginLogService.saveLoginLog(Long.valueOf(userDetails.getUid()));

			log.info("用户[{}]登录成功", userDetails.getUsername());
			if (log.isDebugEnabled()) {
				log.debug("用户详情: {}", userDetails);
				log.debug("用户角色: {}", String.join(", ", userDetails.getRoles()));
				log.debug("用户权限: {}", String.join(", ", userDetails.getPermissions()));
			}

			// 构建登录响应
			return LoginResponseDTO.builder()
				.userId(Long.valueOf(userDetails.getUid()))
				.userName(userDetails.getUsername())
				.nickName(userDetails.getNickName())
				.avatar(userDetails.getAvatar())
				.token(token)
				.tokenType("Bearer")
				.expiresIn(jwtUtil.getExpiration())
				.roles(userDetails.getRoles())
				.permissions(userDetails.getPermissions())
				.build();
		}
		catch (Exception e) {
			log.error("用户[{}]登录失败: {}", loginRequest.getUserName(), e.getMessage());
			throw new BusinessException("用户名或密码错误");
		}
	}

	/**
	 * 用户注册 验证注册信息，创建新用户
	 * @param registerRequest 注册请求
	 */
	@Override
	public void register(RegisterRequestDTO registerRequest) {
		// 验证密码
		if (!registerRequest.getPassword().equals(registerRequest.getConfirmPassword())) {
			throw new BusinessException("两次输入的密码不一致");
		}

		// 验证用户名
		if (!StringUtils.hasText(registerRequest.getUserName())) {
			throw new BusinessException("用户名不能为空");
		}

		// 验证邮箱
		if (!StringUtils.hasText(registerRequest.getEmail())) {
			throw new BusinessException("邮箱不能为空");
		}

		// 验证验证码
		if (!StringUtils.hasText(registerRequest.getCaptcha())) {
			throw new BusinessException("验证码不能为空");
		}

		// 校验验证码
		boolean captchaValid = captchaService.verifyEmailCaptcha(registerRequest.getEmail(),
				registerRequest.getCaptcha());
		if (!captchaValid) {
			throw new BusinessException("验证码错误或已过期");
		}

		// 检查用户名是否已存在
		ApiResponse<UserDTO> apiResponse = userFeign.getUserByUserName(registerRequest.getUserName());
		if (apiResponse.getData() != null) {
			throw new BusinessException("用户名已存在");
		}

		// 加密密码
		BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
		String encodePassword = encoder.encode(registerRequest.getPassword());

		// 创建用户记录
		UserDTO userDTO = UserDTO.builder()
			.nickName(registerRequest.getNickName())
			.userName(registerRequest.getUserName())
			.password(encodePassword)
			.email(registerRequest.getEmail())
			.phonenumber(registerRequest.getPhoneNumber())
			.avatar(null)
			.build();
		userFeign.saveUser(userDTO);

		log.info("用户[{}]注册成功", registerRequest.getUserName());
	}

	/**
	 * 获取当前登录用户的用户名
	 * @return 当前用户名，如果未登录则返回null
	 */
	@Override
	public String getCurrentUsername() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication != null && authentication.isAuthenticated()
				&& !"anonymousUser".equals(authentication.getPrincipal())) {
			if (authentication.getPrincipal() instanceof JwtUserDetails) {
				JwtUserDetails userDetails = (JwtUserDetails) authentication.getPrincipal();
				return userDetails.getUsername();
			}
		}
		return null;
	}

	/**
	 * 用户退出登录 从Redis中删除令牌
	 */
	@Override
	public void logout() {
		try {
			Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
			if (authentication != null && authentication.isAuthenticated()
					&& !"anonymousUser".equals(authentication.getPrincipal())) {
				// 获取用户详情
				JwtUserDetails userDetails = (JwtUserDetails) authentication.getPrincipal();
				String userId = userDetails.getUid();

				// 从请求头中获取当前令牌
				String token = getTokenFromRequest();
				if (token == null) {
					log.warn("未能从请求头中获取到Token，可能无法完全清除用户登录状态");
					// 清除安全上下文并返回成功，让用户端认为登出成功
					SecurityContextHolder.clearContext();
					return;
				}

				try {
					// 尝试从Redis中删除令牌
					redisTokenManager.removeToken(userId, token);
				}
				catch (Exception e) {
					// 如果Redis操作失败，记录日志但不影响登出流程
					log.warn("从Redis删除令牌失败: {}, 但仍会清除本地安全上下文", e.getMessage());
				}

				// 清除安全上下文
				SecurityContextHolder.clearContext();

				log.info("用户[{}]退出登录成功", userId);
			}
			else {
				// 即使用户未认证，也清除安全上下文
				SecurityContextHolder.clearContext();
				log.info("用户未认证或匿名用户，清除安全上下文");
			}
		}
		catch (Exception e) {
			log.error("退出登录失败: {}", e.getMessage());
			// 清除安全上下文
			SecurityContextHolder.clearContext();
			throw new BusinessException("退出登录失败");
		}
	}

	/**
	 * 刷新用户令牌 生成新的JWT令牌并更新Redis
	 * @param userId 用户ID
	 * @return 更新后的登录响应
	 */
	@Override
	public LoginResponseDTO refreshToken(String userId) {
		try {
			Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
			JwtUserDetails userDetails = (JwtUserDetails) authentication.getPrincipal();
			if (userDetails != null && userId.equals(userDetails.getUid())) {
				// 生成新令牌，包含角色和权限信息
				String newToken = jwtUtil.generateToken(userDetails.getUid(), userDetails.getUsername(),
						userDetails.getRoles(), userDetails.getPermissions());
				// 更新Redis中的令牌
				redisTokenManager.storeToken(userDetails.getUid(), newToken, jwtUtil.getExpiration());

				// 构建登录响应
				return LoginResponseDTO.builder()
					.userId(Long.valueOf(userDetails.getUid()))
					.userName(userDetails.getUsername())
					.nickName(userDetails.getNickName())
					.avatar(userDetails.getAvatar())
					.token(newToken)
					.tokenType("Bearer")
					.expiresIn(jwtUtil.getExpiration())
					.roles(userDetails.getRoles())
					.permissions(userDetails.getPermissions())
					.build();
			}
			else {
				throw new BusinessException("无效的用户ID");
			}
		}
		catch (Exception e) {
			log.error("刷新令牌失败: {}", e.getMessage());
			throw new BusinessException("刷新令牌失败");
		}
	}

}