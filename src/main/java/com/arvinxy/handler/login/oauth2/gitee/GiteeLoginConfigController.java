package com.arvinxy.handler.login.oauth2.gitee;

import com.arvinxy.config.CoreProperties;
import com.arvinxy.domain.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @author arvin
 * @date 2026/02/02
 */
@RestController
@RequestMapping("/public/login/gitee")
@RequiredArgsConstructor
public class GiteeLoginConfigController {

	private final CoreProperties coreProperties;

	@GetMapping("/config")
	public Result<Map<String, String>> getA() {
		final Map<String, String> config = Map.of("clientId", coreProperties.getGitee().getClientId(),
				"redirectUri", coreProperties.getGitee().getRedirectUri());
		return Result.data("SUCCESS", config);
	}

}
