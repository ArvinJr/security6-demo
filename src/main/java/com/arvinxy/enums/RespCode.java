package com.arvinxy.enums;

import com.arvinxy.domain.resp.Resp;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 通用状态码
 *
 * @author arvin
 * @date 2026/02/03
 */
@Getter
@AllArgsConstructor
public enum RespCode {

	/* 成功的返回体 */
	OK(200, "请求成功"),
	CREATED(201, "创建成功"),
	UPDATED(202, "更新成功"),
	DELETED(203, "删除成功"),

	/* 失败的返回体 */
	BAD_REQUEST(400, "请求参数错误"),
	UNAUTHORIZED(401, "未授权"),
	EXPIRED(402, "登录已过期"),
	FORBIDDEN(403, "无权限访问"),
	NOT_FOUND(404, "请求的资源不存在"),
	INTERNAL_SERVER_ERROR(500, "服务器内部错误"),
	REPEAT_SUBMIT(600, "表单重复提交");

	/**
	 * 接口状态码
	 */
	private final Integer code;

	/**
	 * 信息描述
	 */
	private final String message;

	public Resp toResp() {
		return Resp.fromResultCode(this);
	}

}
