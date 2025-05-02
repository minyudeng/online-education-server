package net.dmy.common.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.utils.JwtUtil;
import net.dmy.common.utils.RedisTokenManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 通用JWT认证过滤器
 * 解析请求中的JWT令牌，提取用户信息和权限，设置到安全上下文中
 *
 * @author dmy
 * @date 2025-06-20
 */
@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final RedisTokenManager redisTokenManager;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            // 获取JWT令牌
            String jwt = parseJwt(request);
            log.debug("获取JWT令牌: {}", jwt);
            
            if (jwt != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // 从令牌中提取用户信息
                String username = jwtUtil.extractUsername(jwt);
                String userId = jwtUtil.extractUserId(jwt);

                // 验证令牌
                if (userId != null && username != null && !jwtUtil.isTokenExpired(jwt) 
                        && redisTokenManager.validateToken(userId, jwt)) {
                    
                    // 从JWT中提取权限信息
                    List<String> permissions = jwtUtil.extractPermissions(jwt);
                    List<String> roles = jwtUtil.extractRoles(jwt);
                    
                    // 构建权限集合
                    List<SimpleGrantedAuthority> authorities = roles.stream()
                            .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                            .collect(Collectors.toList());
                    
                    // 添加权限
                    authorities.addAll(permissions.stream()
                            .map(SimpleGrantedAuthority::new)
                            .collect(Collectors.toList()));
                    
                    // 创建认证令牌并设置到Security上下文
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            username, null, authorities);
                    
                    // 设置认证信息到安全上下文
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    
                    log.debug("用户[{}]认证成功，权限：{}", username, authorities);
                }
            }
        } catch (Exception e) {
            log.error("无法设置用户认证: {}", e.getMessage());
        }

        filterChain.doFilter(request, response);
    }

    /**
     * 从请求头中解析JWT令牌
     */
    private String parseJwt(HttpServletRequest request) {
        String headerAuth = request.getHeader("Authorization");

        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
            return headerAuth.substring(7);
        }

        return null;
    }
} 