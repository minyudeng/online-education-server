package net.dmy.userserver.feign;

import net.dmy.common.response.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

/**
 * 认证服务Feign客户端
 * 用于调用认证服务的API
 *
 * @author dmy
 * @date 2025-04-24
 */
@FeignClient(name = "auth-server", fallbackFactory = AuthServiceFallbackFactory.class)
public interface AuthServiceClient {

    /**
     * 获取当前认证用户信息
     *
     * @return 当前认证用户信息
     */
    @GetMapping("/auth/user/current")
    Result<Map<String, Object>> getCurrentUser();
} 