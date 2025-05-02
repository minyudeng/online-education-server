package net.dmy.common.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * 白名单配置属性类
 * 用于配置不需要认证的路径
 *
 * @author dmy
 * @date 2025-06-20
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "security.whitelist")
public class WhiteListProperties {
    
    /**
     * 默认的白名单路径
     */
    private List<String> urls = new ArrayList<>();
    
    /**
     * 默认白名单初始化
     */
    public WhiteListProperties() {
        // Swagger相关
        urls.add("/v3/api-docs/**");
        urls.add("/swagger-ui.html");
        urls.add("/swagger-ui/**");
        urls.add("/webjars/**");
        urls.add("/swagger-resources/**");
        urls.add("/doc.html/**");
        urls.add("/favicon.ico");
        
        // 健康检查
        urls.add("/actuator/**");
    }
} 