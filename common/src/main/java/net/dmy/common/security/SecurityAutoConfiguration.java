package net.dmy.common.security;

import net.dmy.common.annotation.EnableCommonSecurity;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.annotation.AnnotationAttributes;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ImportAware;

import java.util.Map;

/**
 * 安全自动配置类
 * 导入安全配置，使其他服务可以通过简单注解启用安全配置
 *
 * @author dmy
 * @date 2025-06-20
 */
@Configuration
@Import(CommonSecurityConfig.class)
@EnableConfigurationProperties(WhiteListProperties.class)
public class SecurityAutoConfiguration implements ImportAware {
    
    @Override
    public void setImportMetadata(AnnotationMetadata importMetadata) {
        Map<String, Object> attributesMap = importMetadata
                .getAnnotationAttributes(EnableCommonSecurity.class.getName());
        
        if (attributesMap != null) {
            AnnotationAttributes attributes = AnnotationAttributes.fromMap(attributesMap);
            boolean enabled = attributes.getBoolean("value");
            
            // 设置系统属性，用于条件配置
            if (!enabled) {
                System.setProperty("security.common.enabled", "false");
            }
        }
    }
} 