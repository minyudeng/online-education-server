package net.dmy.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

@Configuration
public class ResourceConfig {

    @Bean
    public RouterFunction<ServerResponse> faviconRouter() {
        // 返回204无内容状态码
        return RouterFunctions.route()
                .GET("/favicon.ico", request -> ServerResponse.status(HttpStatus.NO_CONTENT).build())
                .build();
    }
}