package com.arvinxy.handler.exception;

import com.arvinxy.commons.BaseException;
import com.arvinxy.domain.Result;
import com.google.gson.Gson;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

/**
 * 捕获 spring security filter chain 中抛出的异常
 *
 * @author arvin
 * @date 2026/02/01
 */
@Slf4j
public class CustomSecurityExceptionHandler extends OncePerRequestFilter {
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
		try {
			filterChain.doFilter(request, response);
		} catch (BaseException e) {
			// TODO 改成200
			final Result<Void> result = Result.<Void>builder()
					.code(e.getCode())
					.msg(e.getMessage())
					.build();

			response.setCharacterEncoding(StandardCharsets.UTF_8.name());
			response.setContentType(MediaType.APPLICATION_JSON_VALUE);

			final PrintWriter writer = response.getWriter();
			writer.print(new Gson().toJson(result));
			writer.flush();
			writer.close();
		} catch (AuthenticationException | AccessDeniedException e) {
			response.setCharacterEncoding(StandardCharsets.UTF_8.name());
			response.setContentType(MediaType.APPLICATION_JSON_VALUE);
			// TODO 改成200
			response.setStatus(HttpStatus.FORBIDDEN.value());

			final PrintWriter writer = response.getWriter();
			writer.print(new Gson().toJson(Result.fail(e.getMessage())));
			writer.flush();
			writer.close();
		} catch (Exception e) {
			log.error(e.getMessage(), e);

			final Result<Void> result = Result.<Void>builder()
					.code("system.error")
					.msg("System Error")
					.build();

			response.setCharacterEncoding(StandardCharsets.UTF_8.name());
			response.setContentType(MediaType.APPLICATION_JSON_VALUE);
			// TODO 改成200
			response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());

			final PrintWriter writer = response.getWriter();
			writer.print(new Gson().toJson(result));
			writer.flush();
			writer.close();
		}
	}
}
