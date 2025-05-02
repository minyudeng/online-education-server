package net.dmy.authservice.config;

import lombok.RequiredArgsConstructor;
import net.dmy.authservice.security.JwtAuthenticationEntryPoint;
import net.dmy.authservice.security.JwtAuthenticationFilter;
import net.dmy.authservice.security.JwtUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security配置类 配置全局安全规则、认证方式和授权规则
 *
 * @author dmy &#064;date 2025-03-29
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

	private final JwtUserDetailsService userDetailsService;

	private final JwtAuthenticationEntryPoint unauthorizedHandler;

	// 添加JwtAuthenticationFilter作为依赖注入
	private final JwtAuthenticationFilter jwtAuthenticationFilter;

	/**
	 * 配置安全过滤链 定义哪些URL路径应该被保护，哪些不应该
	 * @param http HttpSecurity对象
	 * @return 配置好的SecurityFilterChain
	 * @throws Exception 配置过程中可能的异常
	 */
	@Bean
	@Primary  // 标记为主要Bean，优先使用
	public SecurityFilterChain authServerFilterChain(HttpSecurity http) throws Exception {  // 重命名方法
		http
			// 禁用CSRF保护
			.csrf(AbstractHttpConfigurer::disable)
			// 设置异常处理器
			.exceptionHandling(exception -> exception.authenticationEntryPoint(unauthorizedHandler))
			// 禁用会话管理，使用JWT进行无状态认证
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			// 配置请求授权规则
			.authorizeHttpRequests(auth -> auth
				// 允许公开访问的接口
				.requestMatchers("/auth/login", "/auth/logout", "/auth/register", "/auth/captcha", "/auth/user/current")
				.permitAll()
				// Swagger/Knife4j文档接口
				.requestMatchers("/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**", "/webjars/**",
						"/swagger-resources/**", "/doc.html/**", "/favicon.ico")
				.permitAll()
				// 健康检查接口
				.requestMatchers("/actuator/**")
				.permitAll()
				// 其他所有请求必须认证
				.anyRequest()
				.authenticated());

		// 添加JWT过滤器
		http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

	/**
	 * 密码编码器 用于密码的加密和匹配验证
	 * @return BCryptPasswordEncoder实例
	 */
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	/**
	 * 认证管理器 用于处理认证请求
	 * @param authConfig 认证配置
	 * @return AuthenticationManager实例
	 * @throws Exception 配置异常
	 */
	@Bean
	@Primary
	public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
		return authConfig.getAuthenticationManager();
	}

	/**
	 * 认证提供者 配置使用自定义的用户详情服务和密码编码器
	 * @return DaoAuthenticationProvider实例
	 */
	@Bean
	public DaoAuthenticationProvider authenticationProvider() {
		DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
		authProvider.setUserDetailsService(userDetailsService);
		authProvider.setPasswordEncoder(passwordEncoder());
		return authProvider;
	}

}