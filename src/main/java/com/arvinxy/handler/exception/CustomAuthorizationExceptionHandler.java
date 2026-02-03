package com.arvinxy.handler.exception;

import com.arvinxy.domain.Result;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

/**
 * @author arvin
 * @date 2026/02/01
 * <p>
 * 认证成功但无权访问
 */
public class CustomAuthorizationExceptionHandler implements AccessDeniedHandler {
	@Override
	public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) throws IOException, ServletException {
		response.setCharacterEncoding(StandardCharsets.UTF_8.name());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		// TODO 改成200
		response.setStatus(HttpStatus.FORBIDDEN.value());

		final String json = new Gson().toJson(Result.fail("无权访问"));
		final PrintWriter writer = response.getWriter();
		writer.print(json);
		writer.flush();
		writer.close();
	}
}
