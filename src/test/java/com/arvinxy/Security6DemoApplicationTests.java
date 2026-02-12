package com.arvinxy;

import com.arvinxy.utils.JwtUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class Security6DemoApplicationTests {

	@Autowired
	private JwtUtils jwtUtils;

	@Test
	void contextLoads() {

		final String jwt = jwtUtils.createJwt("arvin", "test user", null, 3600_000L);
		System.out.println(jwt);

	}

}
