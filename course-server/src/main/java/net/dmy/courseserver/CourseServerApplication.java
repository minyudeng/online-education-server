package net.dmy.courseserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan({ "net.dmy.courseserver", "net.dmy.common" })
public class CourseServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(CourseServerApplication.class, args);
	}

}
