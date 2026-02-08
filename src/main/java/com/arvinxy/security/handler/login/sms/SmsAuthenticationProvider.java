package com.arvinxy.security.handler.login.sms;

import com.arvinxy.domain.dao.User;
import com.arvinxy.mapper.UserMapper;
import com.arvinxy.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;

/**
 * 短信登录鉴权流程
 *
 * @author arvin
 * @date 2026/02/01
 */
@Component
@RequiredArgsConstructor
public class SmsAuthenticationProvider implements AuthenticationProvider {

	private final UserService userService;
	private final UserMapper userMapper;

	@Override
	public Authentication authenticate(Authentication authentication) throws AuthenticationException {
		final String phone = (String) authentication.getPrincipal();
		final String captcha = (String) authentication.getCredentials();

		// 查数据库，匹配用户信息
		final User user = userService.getUserByPhone(phone);
		if (user == null) {
			throw new BadCredentialsException("用户不存在");
		}

		final SmsAuthentication token = new SmsAuthentication();
		token.setCurrentUser(userMapper.user2userLoginInfo(user));
		// 认证成功一定要设置成 true
		token.setAuthenticated(true);

		return token;
	}

	@Override
	public boolean supports(Class<?> authentication) {
		return SmsAuthentication.class.isAssignableFrom(authentication);
	}
}
