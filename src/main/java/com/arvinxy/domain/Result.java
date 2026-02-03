package com.arvinxy.domain;

import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author arvin
 * @date 2026/02/01
 */
@Data
@Builder
public class Result<T> implements Serializable {
	@Serial
	private static final long serialVersionUID = 4573775393724340142L;

	private String code;
	private String msg;
	private T data;

	public static final String SUCCESS_CODE = "success";
	public static final String FAIL_CODE = "fail";

	public static Result<Void> succeed() {
		return Result.<Void>builder()
				.code(SUCCESS_CODE)
				.msg(SUCCESS_CODE)
				.data(null)
				.build();
	}

	public static Result<Void> succeed(String msg) {
		return Result.<Void>builder()
				.code(SUCCESS_CODE)
				.msg(msg)
				.data(null)
				.build();
	}

	public static Result<Void> fail(String msg) {
		return Result.<Void>builder()
				.code(FAIL_CODE)
				.msg(msg)
				.data(null)
				.build();
	}

	public static <T> Result<T> fail(T data) {
		return Result.<T>builder()
				.code(FAIL_CODE)
				.msg(FAIL_CODE)
				.data(data)
				.build();
	}

	public static <T> Result<T> fail(String msg, T data) {
		return Result.<T>builder()
				.code(FAIL_CODE)
				.msg(msg)
				.data(data)
				.build();
	}

	public static <T> Result<T> data(T data) {
		return Result.<T>builder()
				.code(SUCCESS_CODE)
				.msg(SUCCESS_CODE)
				.data(data)
				.build();
	}

	public static <T> Result<T> data(String msg, T data) {
		return Result.<T>builder()
				.code(SUCCESS_CODE)
				.msg(msg)
				.data(data)
				.build();
	}

}
