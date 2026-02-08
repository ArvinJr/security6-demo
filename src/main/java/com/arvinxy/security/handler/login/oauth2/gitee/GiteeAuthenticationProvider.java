package com.arvinxy.security.handler.login.oauth2.gitee;

import com.arvinxy.commons.BaseException;
import com.arvinxy.domain.dao.User;
import com.arvinxy.mapper.UserMapper;
import com.arvinxy.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * gitee 登录鉴权流程
 *
 * @author arvin
 * @date 2026/02/01
 */
@Component
@RequiredArgsConstructor
public class GiteeAuthenticationProvider implements AuthenticationProvider {

	private final UserService userService;
	private final UserMapper userMapper;
	private final GiteeApiClient giteeApiClient;

	private static final String PLATFORM = "gitee";

	@Override
	public Authentication authenticate(Authentication authentication) throws AuthenticationException {
		final String code = (String) authentication.getCredentials();

		try {
			final String token = giteeApiClient.getTokenByCode(code);
			final Map<String, String> userInfo = giteeApiClient.getUserInfo(token);
			final String openId = userInfo.get("openId");

			// 通过openId去数据库中匹配已有账号信息
			User user = userService.getUserByOpenId(openId, PLATFORM);
			final boolean notBindAccount = user == null;
			if (notBindAccount) {
				// 第一次使用gitee登录，创建一个默认账号
				user = User.builder().build();
				userService.createUserWithOpenId(user, openId, PLATFORM);
			}

			final GiteeAuthentication successAuth = new GiteeAuthentication();
			successAuth.setCurrentUser(userMapper.user2userLoginInfo(user));
			// 认证成功一定要设置成 true
			successAuth.setAuthenticated(true);

			final Map<String, ?> loginDetail = Map.of("needInitUserInfo", notBindAccount,
					"nickname", userInfo.get("nickname"));
			successAuth.setDetails(userInfo.get("nickname"));

			return successAuth;
		} catch (BaseException e) {
			throw new BadCredentialsException(e.getMessage());
		} catch (Exception e) {
			throw new BadCredentialsException("Gitee Authentication Failed", e);
		}
	}

	@Override
	public boolean supports(Class<?> authentication) {
		return GiteeAuthentication.class.isAssignableFrom(authentication);
	}
}
