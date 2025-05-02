package net.dmy.courseserver;

import net.dmy.common.annotation.EnableCommonSecurity;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

/**
 * 课程服务启动类
 * 
 * @author dmy
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@EnableCommonSecurity
@MapperScan("net.dmy.courseserver.mapper")
@ComponentScan({ "net.dmy.courseserver", "net.dmy.common" })
public class CourseServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(CourseServerApplication.class, args);
	}

}
