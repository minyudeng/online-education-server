package net.dmy.authservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.authservice.dto.LoginRequestDTO;
import net.dmy.authservice.dto.LoginResponseDTO;
import net.dmy.authservice.dto.RegisterRequestDTO;
import net.dmy.authservice.feign.UserFeign;
import net.dmy.authservice.security.JwtUserDetails;
import net.dmy.authservice.service.AuthService;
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
			// 生成JWT令牌
			String token = jwtUtil.generateToken(userDetails.getUid(), userDetails.getUsername());
			// 存储令牌到Redis
			redisTokenManager.storeToken(userDetails.getUid(), token, jwtUtil.getExpiration());

			log.info("用户[{}]登录成功", userDetails.getUsername());
			log.info("{}", userDetails);
			// 构建登录响应
			return LoginResponseDTO.builder()
				.userId(Long.valueOf(userDetails.getUid()))
					.userName(userDetails
					.getUsername())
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
		if (!registerRequest.getPassword().equals(registerRequest.getConfirmPassword())) {
			throw new BusinessException("两次输入的密码不一致");
		}
		// 1. 检查用户名是否已存在
		if (registerRequest.getUserName() == null || registerRequest.getUserName().isEmpty()) {
			throw new BusinessException("用户名不能为空");
		}
		ApiResponse<UserDTO> apiResponse = userFeign.getUserByUserName(registerRequest.getUserName());
		if (apiResponse.getData() != null) {
			throw new BusinessException("用户名已存在");
		}
		// 2. 加密密码
		BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
		String encodePassword = encoder.encode(registerRequest.getPassword());
		// 3. 创建用户记录
		UserDTO userDTO = UserDTO.builder()
			.nickName(registerRequest.getNickName())
			.userName(registerRequest.getUserName())
			.password(encodePassword)
			.email(registerRequest.getEmail())
			.phonenumber(registerRequest.getPhoneNumber())
			.avatar(null)
			.build();
		userFeign.saveUser(userDTO);
	}

	/**
	 * 获取当前登录用户的用户名
	 * @return 当前用户名，如果未登录则返回null
	 */
	@Override
	public String getCurrentUsername() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication != null && authentication.isAuthenticated() && !"anonymousUser".equals(authentication.getPrincipal())) {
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
			if (authentication != null && authentication.isAuthenticated() && !"anonymousUser".equals(authentication.getPrincipal())) {
				// 获取用户详情
				JwtUserDetails userDetails = (JwtUserDetails) authentication.getPrincipal();
				String userId = userDetails.getUid();
				
				// 获取当前令牌，从请求头中获取，这里通过安全上下文
				String token = null; // 实际项目中应从请求头中获取

				// 从Redis中删除令牌
				redisTokenManager.removeToken(userId, token);

				// 清除安全上下文
				SecurityContextHolder.clearContext();

				log.info("用户[{}]退出登录成功", userId);
			}
		}
		catch (Exception e) {
			log.error("退出登录失败: {}", e.getMessage());
			throw new BusinessException("退出登录失败");
		}
	}

	/**
	 * 用户退出登录 从Redis中删除令牌
	 * @param userId 用户ID
	 */
	@Override
	public void logout(String userId) {
		try {
			Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
			if (authentication != null) {
				// 获取当前令牌
				String token = null; // 应从请求头中获取，这里简化处理

				// 从Redis中删除令牌
				redisTokenManager.removeToken(userId, token);

				// 清除安全上下文
				SecurityContextHolder.clearContext();

				log.info("用户[{}]退出登录成功", userId);
			}
		}
		catch (Exception e) {
			log.error("用户[{}]退出登录失败: {}", userId, e.getMessage());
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
			log.info(userDetails.toString());

			// 生成新令牌
			String newToken = jwtUtil.generateToken(userDetails.getUid(), userDetails.getUsername());

			// 更新Redis中的令牌
			redisTokenManager.storeToken(userDetails.getUid(), newToken, jwtUtil.getExpiration());

			log.info("用户[{}]令牌刷新成功", userDetails.getUsername());

			// 构建响应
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
		catch (Exception e) {
			log.error("用户[{}]令牌刷新失败: {}", userId, e.getMessage());
			throw new BusinessException("令牌刷新失败");
		}
	}

}