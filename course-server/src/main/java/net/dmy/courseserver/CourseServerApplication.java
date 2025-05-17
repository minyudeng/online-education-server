package net.dmy.courseserver;

import net.dmy.common.annotation.EnableCommonSecurity;
import org.apache.rocketmq.spring.autoconfigure.RocketMQAutoConfiguration;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 课程服务启动类
 * 
 * @author dmy
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@EnableCommonSecurity
@EnableScheduling
@MapperScan("net.dmy.courseserver.mapper")
@ComponentScan({ "net.dmy.courseserver", "net.dmy.common" })
@Import(RocketMQAutoConfiguration.class)
public class CourseServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(CourseServerApplication.class, args);
	}

}
