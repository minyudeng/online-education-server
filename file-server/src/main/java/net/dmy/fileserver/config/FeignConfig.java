package net.dmy.fileserver.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Feign配置类
 * 配置Feign客户端的请求拦截器，转发认证信息
 *
 * @author dmy
 * &#064;date  2025-04-24
 */
@Slf4j
@Configuration
public class FeignConfig {

    /**
     * Feign请求拦截器
     * 将当前请求中的认证信息传递给Feign客户端
     */
    @Bean
    public RequestInterceptor requestInterceptor() {
        return new RequestInterceptor() {
            @Override
            public void apply(RequestTemplate template) {
                ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
                if (attributes != null) {
                    HttpServletRequest request = attributes.getRequest();
                    String authorization = request.getHeader("Authorization");
                    
                    // 记录拦截器工作情况
                    log.debug("Feign拦截器: 请求URL: {}", template.url());
                    log.debug("Feign拦截器: 获取到Authorization头: {}", authorization != null ? 
                            (authorization.length() > 10 ? authorization.substring(0, 10) + "..." : authorization) : "null");
                    
                    // 传递认证头
                    if (authorization != null && authorization.startsWith("Bearer ")) {
                        template.header("Authorization", authorization);
                    } else {
                        log.warn("Feign拦截器: 无法获取Authorization头或格式不正确");
                    }
                } else {
                    log.warn("Feign拦截器: 无法获取当前请求属性");
                }
            }
        };
    }
} 