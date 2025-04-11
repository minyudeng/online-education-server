package net.dmy.liveserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan({ "net.dmy.liveserver", "net.dmy.common" })
public class LiveServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(LiveServerApplication.class, args);
	}

}
