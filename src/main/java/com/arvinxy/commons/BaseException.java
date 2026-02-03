package com.arvinxy.commons;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.http.HttpStatus;

import java.io.Serial;

/**
 * @author arvin
 * @date 2026/02/01
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BaseException extends RuntimeException {

	@Serial
	private static final long serialVersionUID = -4457885209087638881L;

	private final HttpStatus httpStatus;
	private String code;

	public BaseException() {
		this.httpStatus = HttpStatus.BAD_REQUEST;
	}

	public BaseException(HttpStatus httpStatus) {
		this.httpStatus = httpStatus;
	}

	public BaseException(String message) {
		super(message);
		this.httpStatus = HttpStatus.BAD_REQUEST;
	}

	public BaseException(String message, String code) {
		super(message);
		this.httpStatus = HttpStatus.BAD_REQUEST;
		this.code = code;
	}

	public BaseException(String message, HttpStatus httpStatus) {
		super(message);
		this.httpStatus = httpStatus;
	}

	public BaseException(String message, String code, HttpStatus httpStatus) {
		super(message);
		this.httpStatus = httpStatus;
		this.code = code;
	}

	public BaseException(HttpStatus httpStatus, Throwable cause) {
		super(cause);
		this.httpStatus = httpStatus;
	}

	public BaseException(String message, Throwable cause) {
		super(message, cause);
		this.httpStatus = HttpStatus.BAD_REQUEST;
	}

	public BaseException(String message, HttpStatus httpStatus, Throwable cause) {
		super(message, cause);
		this.httpStatus = httpStatus;
	}

	public BaseException(String message, String code, HttpStatus httpStatus, Throwable cause) {
		super(message, cause);
		this.httpStatus = httpStatus;
		this.code = code;
	}
}
