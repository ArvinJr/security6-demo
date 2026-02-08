package com.arvinxy.domain.resp;

import com.arvinxy.enums.RespCode;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serial;

/**
 * 分页返回体
 *
 * @author arvin
 * @date 2026/02/03
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class PageResp<T> extends DataResp<T> {
	@Serial
	private static final long serialVersionUID = -4298235420232967002L;

	/**
	 * 总数据条数
	 */
	private Long total;

	public PageResp(Integer code, String message, T data, Long total) {
		super(code, message, data);
		this.total = total;
	}

	public static <T> PageResp<T> fromResultCode(RespCode respCode, T data, Long total) {
		return new PageResp<>(respCode.getCode(), respCode.getMessage(), data, total);
	}

	public static <T> PageResp<T> ok(T data, Long total) {
		return fromResultCode(RespCode.OK, data, total);
	}
}
