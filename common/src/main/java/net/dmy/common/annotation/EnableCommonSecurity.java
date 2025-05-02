package net.dmy.common.annotation;

import net.dmy.common.security.SecurityAutoConfiguration;
import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * 启用通用安全配置的注解
 * 微服务只需要在启动类上添加此注解即可启用安全配置
 *
 * @author dmy
 * @date 2025-06-20
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Import(SecurityAutoConfiguration.class)
public @interface EnableCommonSecurity {
    
    /**
     * 是否启用通用安全配置，默认为true
     * 此属性会自动设置 security.common.enabled 属性
     */
    boolean value() default true;
} 