package com.arvinxy.security.handler.login.oauth2.gitee;

import com.arvinxy.domain.resp.DataResp;
import com.arvinxy.domain.resp.Resp;
import com.arvinxy.properties.SecurityProperties;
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

	private final SecurityProperties securityProperties;

	@GetMapping("/config")
	public Resp getA() {
		final Map<String, String> config = Map.of("clientId", securityProperties.getNamedOauth("GITEE").getClientId(),
				"redirectUri", securityProperties.getNamedOauth("GITEE").getRedirectUri());
		return DataResp.ok(config);
	}

}
