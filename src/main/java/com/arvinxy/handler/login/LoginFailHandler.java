package com.arvinxy.handler.login;

import com.arvinxy.domain.Result;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

/**
 * @author arvin
 * @date 2026/02/01
 */
@Component
public class LoginFailHandler implements AuthenticationFailureHandler {
	@Override
	public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException, ServletException {
		response.setCharacterEncoding(StandardCharsets.UTF_8.name());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);

		final Result<Void> result = Result.<Void>builder()
				.code("login.fail")
				.msg(exception.getMessage())
				.build();

		final PrintWriter writer = response.getWriter();
		writer.print(new Gson().toJson(result));
		writer.flush();
		writer.close();
	}
}
