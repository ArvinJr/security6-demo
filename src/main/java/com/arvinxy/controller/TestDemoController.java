package com.arvinxy.controller;

import com.arvinxy.domain.Result;
import com.arvinxy.handler.login.UserLoginInfo;
import com.arvinxy.handler.resource.openapi.OpenApiLoginInfo;
import com.google.gson.Gson;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author arvin
 * @date 2026/02/01
 */
@RestController
@RequestMapping("/open-api")
public class TestDemoController {

	@GetMapping("/business-1")
	public Result<UserLoginInfo> getA() {
		final UserLoginInfo userLoginInfo = (UserLoginInfo) SecurityContextHolder.getContext()
				.getAuthentication()
				.getPrincipal();

		System.out.println("自家用户登录信息：" + new Gson().toJson(userLoginInfo));
		return Result.data("测试接口1", userLoginInfo);
	}

	@GetMapping("/business-2")
	public Result<OpenApiLoginInfo> getB() {
		final OpenApiLoginInfo userLoginInfo = (OpenApiLoginInfo) SecurityContextHolder.getContext()
				.getAuthentication()
				.getPrincipal();

		System.out.println("三方API登录信息：" + new Gson().toJson(userLoginInfo));
		return Result.data("测试接口2", userLoginInfo);
	}

	@GetMapping("/business-3")
	public Result<Authentication> getC() {
		final Authentication authentication = SecurityContextHolder.getContext()
				.getAuthentication();

		System.out.println("登录信息：" + new Gson().toJson(authentication));
		return Result.data("测试接口3", authentication);
	}

}
