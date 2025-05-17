package net.dmy.userserver;

import net.dmy.common.annotation.EnableCommonSecurity;
import org.apache.rocketmq.spring.autoconfigure.RocketMQAutoConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;

/**
 * 用户服务启动类
 *
 * @author dmy
 * @date 2025-03-29
 */
@EnableFeignClients
@EnableDiscoveryClient
@SpringBootApplication
@EnableCommonSecurity
@ComponentScan({ "net.dmy.userserver", "net.dmy.common" })
@Import(RocketMQAutoConfiguration.class)
public class UserServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(UserServerApplication.class, args);
	}

}
