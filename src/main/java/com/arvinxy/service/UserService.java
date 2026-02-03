package com.arvinxy.service;

import com.arvinxy.domain.dao.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * @author arvin
 * @date 2026/02/01
 */
@Service
@RequiredArgsConstructor
public class UserService {

	private final PasswordEncoder passwordEncoder;

	public User getUserFromDb(String username) {
		if (username.equals("admin")) {
			return User.builder()
					.userId(1001L)
					.username("admin")
					.roleId("admin")
					.password(passwordEncoder.encode("admin"))
					.build();
		}
		return null;
	}

	public User getUserByPhone(String phoneNumber) {
		if (phoneNumber.equals("1234567890")) {
			return User.builder()
					.userId(1002L)
					.username("manager")
					.roleId("manager")
					.password(passwordEncoder.encode("manager"))
					.phone("1234567890")
					.build();
		}

		return null;
	}

	public User getUserByOpenId(String openId, String thirdPlatform) {
		if (thirdPlatform.equals("gitee")) {
			return User.builder()
					.userId(1003L)
					.username("Tom")
					.roleId("manager")
					.password(passwordEncoder.encode("manager"))
					.phone("123000123")
					.build();
		}
		return null;
	}

	public void createUserWithOpenId(User user, String openId, String thirdPlatform) {
		System.out.println("在数据库创建一个user");
		System.out.println("user 绑定 openId");
	}

}
