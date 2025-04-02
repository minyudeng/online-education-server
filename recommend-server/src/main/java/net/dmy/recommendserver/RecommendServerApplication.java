package net.dmy.recommendserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan({ "net.dmy.recommendserver", "net.dmy.common" })
public class RecommendServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(RecommendServerApplication.class, args);
	}

}
