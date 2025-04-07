package net.dmy.authservice.service;

import net.dmy.authservice.dto.LoginRequestDTO;
import net.dmy.authservice.dto.LoginResponseDTO;
import net.dmy.authservice.dto.RegisterRequestDTO;

/**
 * 认证服务接口 定义认证相关业务逻辑的接口方法
 *
 * @author dmy &#064;date 2025-03-29
 */
public interface AuthService {

	/**
	 * 用户登录
	 * @param loginRequest 登录请求
	 * @return 登录响应，包含用户信息和令牌
	 */
	LoginResponseDTO login(LoginRequestDTO loginRequest);

	/**
	 * 用户注册
	 * @param registerRequest 注册请求
	 */
	void register(RegisterRequestDTO registerRequest);

	/**
	 * 获取当前登录用户的用户名
	 * @return 当前用户名，如果未登录则返回null
	 */
	String getCurrentUsername();
	
	/**
	 * 用户退出登录（无参版本）
	 * 从安全上下文中获取用户信息并执行登出
	 */
	void logout();
	
	/**
	 * 用户退出登录
	 * @param userId 用户ID
	 */
	void logout(String userId);

	/**
	 * 刷新用户令牌
	 * @param userId 用户ID
	 * @return 更新后的登录响应
	 */
	LoginResponseDTO refreshToken(String userId);

}