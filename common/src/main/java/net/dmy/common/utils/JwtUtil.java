package net.dmy.common.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.exception.BusinessException;
import net.dmy.common.pojo.dto.UserDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * JWT工具类 负责JWT令牌的生成、解析和验证
 *
 * @author dmy
 * @date 2025−03−26
 */
@Slf4j
@Component
public class JwtUtil {

	/**
	 * JWT签名密钥 通过配置文件注入，用于对令牌进行签名和验证
	 */
	@Value("${jwt.secret-key:mySecretKey}")
	private String secret;

	/**
	 * 令牌过期时间（秒） 通过配置文件注入，指定令牌的有效期
	 */
	@Value("${jwt.ttl:86400}")
	private Long expiration;

	/**
	 * 从令牌中提取用户ID
	 * @param token JWT令牌
	 * @return 用户ID
	 */
	public String extractUserId(String token) {
		return extractClaim(token, claims -> claims.get("userId", String.class));
	}

	/**
	 * 从令牌中提取用户名
	 * @param token JWT令牌
	 * @return 用户名
	 */
	public String extractUsername(String token) {
		return extractClaim(token, Claims::getSubject);
	}

	/**
	 * 从令牌中提取过期时间
	 * @param token JWT令牌
	 * @return 过期时间
	 */
	public Date extractExpiration(String token) {
		return extractClaim(token, Claims::getExpiration);
	}

	/**
	 * 从令牌中提取角色列表
	 * @param token JWT令牌
	 * @return 角色列表
	 */
	@SuppressWarnings("unchecked")
	public List<String> extractRoles(String token) {
		try {
			return extractClaim(token, claims -> claims.get("roles", List.class));
		}
		catch (Exception e) {
			log.error("提取角色信息失败: {}", e.getMessage());
			return new ArrayList<>();
		}
	}

	/**
	 * 从令牌中提取权限列表
	 * @param token JWT令牌
	 * @return 权限列表
	 */
	@SuppressWarnings("unchecked")
	public List<String> extractPermissions(String token) {
		try {
			return extractClaim(token, claims -> claims.get("permissions", List.class));
		}
		catch (Exception e) {
			log.error("提取权限信息失败: {}", e.getMessage());
			return new ArrayList<>();
		}
	}

	/**
	 * 从令牌中提取指定的声明
	 * @param token JWT令牌
	 * @param claimsResolver 声明解析函数
	 * @param <T> 返回类型
	 * @return 解析后的声明值
	 */
	public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
		final Claims claims = extractAllClaims(token);
		return claimsResolver.apply(claims);
	}

	/**
	 * 从令牌中提取所有声明
	 * @param token JWT令牌
	 * @return 所有声明
	 */
	private Claims extractAllClaims(String token) {
		try {
			return Jwts.parser().setSigningKey(secret).parseClaimsJws(token).getBody();
		}
		catch (Exception e) {
			log.error("JWT令牌解析失败: {}", e.getMessage());
			throw e;
		}
	}

	/**
	 * 检查令牌是否已过期
	 * @param token JWT令牌
	 * @return 如果过期返回true，否则返回false
	 */
	public Boolean isTokenExpired(String token) {
		try {
			final Date expiration = extractExpiration(token);
			return expiration.before(new Date());
		}
		catch (Exception e) {
			log.error("JWT令牌过期检查失败: {}", e.getMessage());
			return true;
		}
	}

	/**
	 * 生成包含用户角色和权限的JWT令牌
	 * @param userId 用户ID
	 * @param username 用户名
	 * @param roles 用户角色列表
	 * @param permissions 用户权限列表
	 * @return 生成的JWT令牌字符串
	 */
	public String generateToken(String userId, String username, List<String> roles, List<String> permissions) {
		Map<String, Object> claims = new HashMap<>();
		claims.put("userId", userId);
		claims.put("roles", roles);
		claims.put("permissions", permissions);

		// 当前时间
		Date now = new Date();
		// 过期时间
		Date expiryDate = new Date(now.getTime() + expiration * 1000);

		return Jwts.builder()
			.setClaims(claims)
			// 设置主题（用户名）
			.setSubject(username)
			// 设置签发时间
			.setIssuedAt(now)
			// 设置过期时间
			.setExpiration(expiryDate)
			// 使用HS256算法和密钥签名
			.signWith(SignatureAlgorithm.HS256, secret)
			.compact();
	}

	/**
	 * 获取令牌过期时间（秒）
	 * @return 令牌过期时间
	 */
	public Long getExpiration() {
		return expiration;
	}

	/**
	 * 验证令牌
	 * @param token JWT令牌
	 * @param username 用于验证的用户名
	 * @return 如果令牌有效且用户名匹配返回true，否则返回false
	 */
	public Boolean validateToken(String token, String username) {
		try {
			final String extractedUsername = extractUsername(token);
			return (extractedUsername.equals(username) && !isTokenExpired(token));
		}
		catch (Exception e) {
			log.error("JWT令牌验证失败: {}", e.getMessage());
			return false;
		}
	}

	/**
	 * 从ServerHttpRequest请求中获取Token
	 * @param request 请求对象
	 * @return Token字符串，如果没有则返回null
	 */
	public String getToken(ServerHttpRequest request) {
		String token = request.getHeaders().getFirst("Authorization");
		if (StringUtils.hasText(token) && token.startsWith("Bearer ")) {
			return token.substring(7);
		}

		return null;
	}

	/**
	 * 从请求头字符串中获取Token
	 * @param authorizationHeader 认证头字符串
	 * @return Token字符串，如果没有则返回null
	 */
	public String getToken(String authorizationHeader) {
		if (StringUtils.hasText(authorizationHeader) && authorizationHeader.startsWith("Bearer ")) {
			return authorizationHeader.substring(7);
		}
		return null;
	}

	public UserDTO getCurrentUser(HttpServletRequest request) {
		try {
			// 获取Authorization头
			String authHeader = request.getHeader("Authorization");

			// 从Authorization头获取Token
			String token = this.getToken(authHeader);
			if (token == null) {
				log.error("未提供有效的认证令牌");
				throw new BusinessException("用户未认证");
			}

			// 从token中获取用户名
			String username = this.extractUsername(token);
			if (username == null) {
				log.error("从令牌中无法提取用户名");
				throw new BusinessException("无效的认证令牌");
			}

			// 从token中获取id
			Long userId = Long.valueOf(this.extractUserId(token));
            // 查询用户信息
			return UserDTO.builder().userName(username).id(userId).build();
		}
		catch (Exception e) {
			log.error("获取当前用户信息失败: {}", e.getMessage(), e);
			throw new BusinessException("获取当前用户信息失败: " + e.getMessage());
		}
	}

}