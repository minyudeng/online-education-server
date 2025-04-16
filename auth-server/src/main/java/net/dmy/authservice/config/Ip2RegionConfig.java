package net.dmy.authservice.config;

import lombok.extern.slf4j.Slf4j;
import org.lionsoul.ip2region.xdb.Searcher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;

/**
 * IP归属地查询配置
 *
 * @author dmy
 * @date 2025-04-16
 */
@Slf4j
@Configuration
public class Ip2RegionConfig {

    @Bean
    public Searcher ip2regionSearcher() {
        try {
            // 从classpath加载ip2region.xdb文件
            ClassPathResource resource = new ClassPathResource("ip2region.xdb");
            byte[] cBuff = resource.getInputStream().readAllBytes();
            
            // 创建完全基于内存的查询对象
            Searcher searcher = Searcher.newWithBuffer(cBuff);
            log.info("ip2region初始化成功");
            return searcher;
        } catch (IOException e) {
            log.error("初始化ip2region失败: {}", e.getMessage());
            throw new RuntimeException("初始化ip2region失败", e);
        }
    }
} 