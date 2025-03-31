package net.dmy.userserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 用户服务应用程序
 * 提供用户管理、认证授权、角色权限等功能
 *
 * @author dmy
 * @date 2025-03-29
 */
@SpringBootApplication
@ComponentScan({ "net.dmy.userserver", "net.dmy.common" })
public class UserServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(UserServerApplication.class, args);
	}

}
