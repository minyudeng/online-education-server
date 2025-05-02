package net.dmy.common.security;

import lombok.RequiredArgsConstructor;
import net.dmy.common.utils.JwtUtil;
import net.dmy.common.utils.RedisTokenManager;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * 通用安全配置类 
 * 提供基础的Spring Security配置，被所有微服务共享
 *
 * @author dmy
 * @date 2025-06-20
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
@ConditionalOnProperty(name = "security.common.enabled", matchIfMissing = true)
public class CommonSecurityConfig {

    private final JwtUtil jwtUtil;
    private final RedisTokenManager redisTokenManager;
    private final WhiteListProperties whiteListProperties;

    /**
     * 配置安全过滤链
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 禁用CSRF保护
            .csrf(AbstractHttpConfigurer::disable)
            // 禁用会话管理，使用JWT进行无状态认证
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // 配置请求授权规则
            .authorizeHttpRequests(auth -> {
                // 添加白名单路径
                String[] whiteListArray = whiteListProperties.getUrls().toArray(new String[0]);
                auth.requestMatchers(whiteListArray).permitAll();
                
                // 其他所有请求必须认证
                auth.anyRequest().authenticated();
            });

        // 添加JWT过滤器
        http.addFilterBefore(new JwtAuthenticationFilter(jwtUtil, redisTokenManager), 
                UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * 认证管理器
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
} 