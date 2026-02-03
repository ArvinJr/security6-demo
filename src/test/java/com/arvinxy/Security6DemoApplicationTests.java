package com.arvinxy;

import com.arvinxy.service.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class Security6DemoApplicationTests {

	@Autowired
	private JwtService jwtService;

	@Test
	void contextLoads() {

		final String jwt = jwtService.createJwt("arvin", "test user", null, 3600_000L);
		System.out.println(jwt);

	}

}
