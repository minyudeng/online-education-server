package net.dmy.authservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.response.Result;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户信息控制器
 * 提供获取当前认证用户信息的API
 *
 * @author dmy
 * @date 2025-04-24
 */
@Slf4j
@RestController
@RequestMapping("/auth/user")
@RequiredArgsConstructor
@Tag(name = "用户信息", description = "用户信息相关接口")
public class UserInfoController {

    /**
     * 获取当前认证用户信息
     *
     * @return 当前认证用户信息
     */
    @GetMapping("/current")
    @Operation(summary = "获取当前认证用户信息", description = "获取当前登录用户的基本信息")
    public Result<Map<String, Object>> getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        // 详细记录认证信息，便于调试
        log.info("认证类型: {}", auth != null ? auth.getClass().getName() : "null");
        log.info("认证详情: {}", auth != null ? auth.toString() : "null");
        log.info("认证主体: {}", auth != null ? auth.getPrincipal() : "null");
        log.info("是否认证: {}", auth != null ? auth.isAuthenticated() : "false");
        
        if (auth != null && auth.isAuthenticated() && !auth.getPrincipal().equals("anonymousUser")) {
            String username = auth.getName();
            
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("username", username);
            userInfo.put("authenticated", true);
            userInfo.put("authorities", auth.getAuthorities());
            
            return Result.success(userInfo);
        }

        if (auth != null && auth.isAuthenticated() && auth.getPrincipal().equals("anonymousUser")) {
            log.warn("请求已认证但为匿名用户，可能是JWT令牌丢失或未正确传递");
            return Result.fail(401, "未检测到有效的认证令牌");
        }
        
        return Result.fail(401, "用户未认证");
    }
} 