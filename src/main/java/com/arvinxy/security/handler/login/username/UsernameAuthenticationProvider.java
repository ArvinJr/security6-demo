package com.arvinxy.security.handler.login.username;

import com.arvinxy.domain.dao.User;
import com.arvinxy.mapper.UserMapper;
import com.arvinxy.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 用户名密码登录的鉴权流程
 *
 * @author arvin
 * @date 2026/02/01
 */
@Component
@RequiredArgsConstructor
public class UsernameAuthenticationProvider implements AuthenticationProvider {

	private final PasswordEncoder passwordEncoder;
	private final UserService userService;
	private final UserMapper userMapper;

	@Override
	public Authentication authenticate(Authentication authentication) throws AuthenticationException {
		final String username = (String) authentication.getPrincipal();
		final String password = (String) authentication.getCredentials();

		// 查数据库，匹配用户信息
		final User user = userService.getUserFromDb(username);
		if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
			throw new BadCredentialsException("用户名或密码错误");
		}

		final UsernameAuthentication token = new UsernameAuthentication();
		token.setCurrentUser(userMapper.user2userLoginInfo(user));
		// 认证成功一定要设置成 true
		token.setAuthenticated(true);

		return token;
	}

	@Override
	public boolean supports(Class<?> authentication) {
		return UsernameAuthentication.class.isAssignableFrom(authentication);
	}
}
