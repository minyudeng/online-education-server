package net.dmy.learningserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan({ "net.dmy.learningserver", "net.dmy.common" })
public class LearningServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(LearningServerApplication.class, args);
	}

}
