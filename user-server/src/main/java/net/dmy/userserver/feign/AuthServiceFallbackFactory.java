package net.dmy.userserver.feign;

import lombok.extern.slf4j.Slf4j;
import net.dmy.common.response.Result;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 认证服务Feign客户端降级工厂
 * 处理认证服务调用异常时的降级处理
 *
 * @author dmy
 * @date 2025-04-24
 */
@Slf4j
@Component
public class AuthServiceFallbackFactory implements FallbackFactory<AuthServiceClient> {

    @Override
    public AuthServiceClient create(Throwable cause) {
        return new AuthServiceClient() {
            @Override
            public Result<Map<String, Object>> getCurrentUser() {
                log.error("获取当前用户信息失败: {}", cause.getMessage());
                return Result.fail(500, "获取用户信息失败：" + cause.getMessage());
            }
        };
    }
} 