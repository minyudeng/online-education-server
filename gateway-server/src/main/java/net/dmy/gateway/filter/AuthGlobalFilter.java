package net.dmy.gateway.filter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.utils.JwtUtil;
import net.dmy.common.utils.RedisTokenManager;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;

/**
 * 全局认证过滤器 处理所有经过网关的请求，进行JWT令牌预检查
 *
 * @author dmy
 * @date 2025-03-29
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthGlobalFilter implements GlobalFilter, Ordered {

	/**
	 * 白名单路径列表 这些路径不需要认证就可以访问
	 */
	private static final List<String> WHITE_LIST = Arrays.asList("/auth/login",
			"/auth/register",
			"/auth/captcha",
			// Swagger/Knife4j 相关路径
			"/*/v3/api-docs", "/*/v3/api-docs/**", "/user/v3/api-docs", "/auth/v3/api-docs", "/doc.html",
			"/swagger-ui/**");
			
	private final JwtUtil jwtUtil;
	
	private final RedisTokenManager redisTokenManager;

	/**
	 * 过滤器主要处理逻辑
	 * @param exchange 服务Web交换
	 * @param chain 网关过滤器链
	 * @return Mono<Void>
	 */
	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
		ServerHttpRequest request = exchange.getRequest();
		String path = request.getURI().getPath();

		// 检查是否为白名单路径
		if (isWhiteListPath(path)) {
			return chain.filter(exchange);
		}

		// 获取Token
		String token = getToken(request);
		if (!StringUtils.hasText(token)) {
			log.warn("未提供认证令牌，拒绝访问: {}", path);
			exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
			return exchange.getResponse().setComplete();
		}

		// JWT令牌格式校验（简单检查）
		if (token.split("\\.").length != 3) {
			log.warn("无效的令牌格式，拒绝访问: {}", path);
			exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
			return exchange.getResponse().setComplete();
		}
		
		try {
			// 从令牌中提取用户ID和用户名
			String userId = jwtUtil.extractUserId(token);
			String username = jwtUtil.extractUsername(token);
			
			// 检查令牌是否过期
			if (jwtUtil.isTokenExpired(token)) {
				log.warn("令牌已过期，拒绝访问: {}", path);
				exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
				return exchange.getResponse().setComplete();
			}
			
			// 验证Redis中的令牌
			if (!redisTokenManager.validateToken(userId, token)) {
				log.warn("Redis中未找到有效令牌或令牌不匹配，拒绝访问: {}", path);
				exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
				return exchange.getResponse().setComplete();
			}
		} catch (Exception e) {
			log.error("令牌验证失败: {}", e.getMessage());
			exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
			return exchange.getResponse().setComplete();
		}

		// 路由到目标服务
		ServerHttpRequest newRequest = request.mutate().header("Authorization", "Bearer " + token).build();
		return chain.filter(exchange.mutate().request(newRequest).build());
	}

	/**
	 * 获取过滤器顺序，数字小的先执行
	 * @return 过滤器顺序
	 */
	@Override
	public int getOrder() {
		return 0;
	}

	/**
	 * 判断路径是否在白名单中
	 * @param path 请求路径
	 * @return 如果在白名单中返回true，否则返回false
	 */
	private boolean isWhiteListPath(String path) {
		// 打印路径以便调试
		log.debug("正在检查路径是否在白名单中: {}", path);

		// 精确匹配检查
		if (WHITE_LIST.contains(path)) {
			log.debug("路径精确匹配白名单: {}", path);
			return true;
		}

		// 检查通配符和前缀匹配
		for (String pattern : WHITE_LIST) {
			// 处理 ** 通配符
			if (pattern.endsWith("/**")) {
				String prefix = pattern.substring(0, pattern.length() - 3);
				if (path.startsWith(prefix)) {
					log.debug("路径前缀匹配白名单: {} 匹配模式 {}", path, pattern);
					return true;
				}
			}

			// 处理单级目录通配符 /*/v3/api-docs
			if (pattern.equals("/*/v3/api-docs") || pattern.equals("/*/v3/api-docs/**")) {
				String[] segments = path.split("/");
				if (segments.length >= 4 && segments[2].equals("v3") && segments[3].startsWith("api-docs")) {
					log.debug("路径通配符匹配白名单: {} 匹配模式 {}", path, pattern);
					return true;
				}
			}

			// 处理多级目录通配符 /**/v3/api-docs
			if (pattern.equals("/**/v3/api-docs") || pattern.equals("/**/v3/api-docs/**")) {
				if (path.contains("/v3/api-docs")) {
					log.debug("路径多级通配符匹配白名单: {} 匹配模式 {}", path, pattern);
					return true;
				}
			}
		}

		// 不在白名单中
		log.debug("路径不在白名单中: {}", path);
		return false;
	}

	/**
	 * 从请求中获取Token
	 * @param request 请求对象
	 * @return Token字符串，如果没有则返回null
	 */
	private String getToken(ServerHttpRequest request) {
		String token = request.getHeaders().getFirst("Authorization");
		if (StringUtils.hasText(token) && token.startsWith("Bearer ")) {
			return token.substring(7);
		}

		return null;
	}

}