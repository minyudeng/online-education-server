package net.dmy.recommendserver;

import net.dmy.common.annotation.EnableCommonSecurity;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@EnableCommonSecurity
@ComponentScan({ "net.dmy.recommendserver", "net.dmy.common" })
@MapperScan("net.dmy.recommendserver.repository")
public class RecommendServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(RecommendServerApplication.class, args);
	}

}
