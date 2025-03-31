package net.dmy.common.utils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Redis Token管理工具类 负责在Redis中存储和管理JWT令牌，支持令牌刷新和失效处理
 *
 * @author dmy &#064;date 2025-03-29
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisTokenManager {

	private final RedisTemplate<String, Object> redisTemplate;

	/**
	 * Redis中存储Token的键前缀
	 */
	private static final String TOKEN_PREFIX = "auth:token:";

	/**
	 * Redis中存储黑名单Token的键前缀
	 */
	private static final String TOKEN_BLACKLIST_PREFIX = "auth:token:blacklist:";

	/**
	 * 存储Token到Redis
	 * @param userId 用户ID
	 * @param token JWT令牌
	 * @param expireTime 过期时间(秒)
	 */
	public void storeToken(String userId, String token, long expireTime) {
		String key = TOKEN_PREFIX + userId;
		redisTemplate.opsForValue().set(key, token, expireTime, TimeUnit.SECONDS);
		log.info("用户[{}]的令牌已存储到Redis，过期时间为{}秒", userId, expireTime);
	}

	/**
	 * 检查Token是否存在于Redis中
	 * @param userId 用户ID
	 * @param token JWT令牌
	 * @return 如果Token存在且有效返回true，否则返回false
	 */
	public boolean validateToken(String userId, String token) {
		String key = TOKEN_PREFIX + userId;
		Object storedToken = redisTemplate.opsForValue().get(key);

		// 检查Token是否在黑名单中
		if (isTokenBlacklisted(token)) {
			log.warn("用户[{}]的令牌在黑名单中，拒绝访问", userId);
			return false;
		}

		boolean result = storedToken != null && storedToken.equals(token);
		if (!result) {
			log.warn("用户[{}]的令牌验证失败", userId);
		}
		return result;
	}

	/**
	 * 从Redis中删除Token
	 * @param userId 用户ID
	 * @param token 要删除的令牌
	 */
	public void removeToken(String userId, String token) {
		String key = TOKEN_PREFIX + userId;
		redisTemplate.delete(key);

		// 将Token添加到黑名单
		addToBlacklist(token, 3600); // 黑名单保留1小时
		log.info("用户[{}]的令牌已从Redis中删除并加入黑名单", userId);
	}

	/**
	 * 将Token添加到黑名单
	 * @param token JWT令牌
	 * @param expireTime 黑名单过期时间(秒)
	 */
	private void addToBlacklist(String token, long expireTime) {
		String key = TOKEN_BLACKLIST_PREFIX + token;
		redisTemplate.opsForValue().set(key, true, expireTime, TimeUnit.SECONDS);
	}

	/**
	 * 检查Token是否在黑名单中
	 * @param token JWT令牌
	 * @return 如果在黑名单中返回true，否则返回false
	 */
	private boolean isTokenBlacklisted(String token) {
		String key = TOKEN_BLACKLIST_PREFIX + token;
		return Boolean.TRUE.equals(redisTemplate.hasKey(key));
	}

	/**
	 * 刷新Token过期时间
	 * @param userId 用户ID
	 * @param token JWT令牌
	 * @param expireTime 新的过期时间(秒)
	 * @return 如果刷新成功返回true，否则返回false
	 */
	public boolean refreshToken(String userId, String token, long expireTime) {
		if (validateToken(userId, token)) {
			storeToken(userId, token, expireTime);
			log.info("用户[{}]的令牌已刷新，新的过期时间为{}秒", userId, expireTime);
			return true;
		}
		return false;
	}

}