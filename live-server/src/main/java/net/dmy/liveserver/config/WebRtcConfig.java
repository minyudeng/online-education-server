package net.dmy.liveserver.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * WebRTC服务器配置
 * @author dmy
 */
@Getter
@Configuration
public class WebRtcConfig {

    /**
     * -- GETTER --
     *  获取WebRTC服务器地址
     */
    @Value("${webrtc.server.url:http://localhost:3000}")
    private String webrtcServerUrl;

    /**
     * -- GETTER --
     *  获取WebRTC Socket服务器地址
     */
    @Value("${webrtc.socket.url:http://localhost:3000}")
    private String webrtcSocketUrl;

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

}