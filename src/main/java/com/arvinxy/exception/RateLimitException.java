package com.arvinxy.exception;

import com.arvinxy.enums.RespCode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 限流异常
 *
 * @author arvin
 * @date 2026/02/13
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RateLimitException extends RuntimeException {

	/**
	 * 响应状态码
	 */
	private RespCode respCode;

	/**
	 * 剩余等待时间（秒）
	 */
	private Long remainingTime;

	/**
	 * 消息
	 */
	private String message;

	public RateLimitException(RespCode respCode, String message) {
		super(message);
		this.respCode = respCode;
		this.message = message;
	}

	public RateLimitException(RespCode respCode, Long remainingTime) {
		super(respCode.getMessage());
		this.respCode = respCode;
		this.remainingTime = remainingTime;
		this.message = respCode.getMessage() + "，请 " + remainingTime + " 秒后再试";
	}
}