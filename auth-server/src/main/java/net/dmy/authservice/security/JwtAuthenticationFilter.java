package net.dmy.authservice.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.utils.JwtUtil;
import net.dmy.common.utils.RedisTokenManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT认证过滤器 拦截所有请求，验证JWT令牌并设置认证信息
 *
 * @author dmy &#064;date 2025-03-29
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final JwtUtil jwtUtil;

	private final RedisTokenManager redisTokenManager;

	private final JwtUserDetailsService userDetailsService;

	/**
	 * 过滤请求 验证JWT令牌，如果有效则设置认证信息
	 * @param request 请求对象
	 * @param response 响应对象
	 * @param filterChain 过滤器链
	 * @throws ServletException Servlet异常
	 * @throws IOException IO异常
	 */
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		try {
			// 获取JWT令牌
			String jwt = parseJwt(request);
			log.info("获取JWT令牌: {}", jwt);
			if (jwt != null) {
				// 从令牌中提取用户信息
				String username = jwtUtil.extractUsername(jwt);
				String userId = jwtUtil.extractUserId(jwt);

				// 验证令牌
				if (userId != null && username != null && SecurityContextHolder.getContext().getAuthentication() == null
						&& jwtUtil.validateToken(jwt, username) && redisTokenManager.validateToken(userId, jwt)) {

					// 加载用户详情 - 这里包含用户的角色和权限信息
					UserDetails userDetails = userDetailsService.loadUserByUsername(username);

					// 创建认证令牌并设置到Security上下文
					// 将用户详情和权限设置到认证对象中
					UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
							userDetails, null, userDetails.getAuthorities());

					// 设置请求详情
					authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

					// 设置认证信息到安全上下文
					SecurityContextHolder.getContext().setAuthentication(authentication);

					// 输出用户权限信息便于调试
					if (log.isDebugEnabled()) {
						log.debug("用户[{}]认证成功，权限：{}", username,
								userDetails.getAuthorities()
									.stream()
									.map(auth -> auth.getAuthority())
									.reduce("", (a, b) -> a + ", " + b));
					}
					else {
						log.info("用户[{}]认证成功", username);
					}
				}
			}
		}
		catch (Exception e) {
			log.error("无法设置用户认证: {}", e.getMessage());
		}

		filterChain.doFilter(request, response);
	}

	/**
	 * 从请求头中解析JWT令牌
	 * @param request 请求对象
	 * @return JWT令牌，如果没有则返回null
	 */
	private String parseJwt(HttpServletRequest request) {
		String headerAuth = request.getHeader("Authorization");

		if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
			return headerAuth.substring(7);
		}

		return null;
	}

}