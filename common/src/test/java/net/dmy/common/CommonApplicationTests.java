package net.dmy.common;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@TestPropertySource(properties = { "spring.main.allow-bean-definition-overriding=true" })
class CommonApplicationTests {

	@Test
	void contextLoads() {
	}

}
