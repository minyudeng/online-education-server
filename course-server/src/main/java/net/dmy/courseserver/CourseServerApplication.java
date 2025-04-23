package net.dmy.courseserver;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 课程服务启动类
 * 
 * @author dmy
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@MapperScan("net.dmy.courseserver.mapper")
public class CourseServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(CourseServerApplication.class, args);
	}

}
