package com.arvinxy.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Map;

/**
 * 实体工具类
 *
 * @author arvin
 * @date 2026/02/05
 */
public class EntityUtils {

	private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

	/**
	 * 将实体对象转换为Map结构。
	 *
	 * @param <T>    实体对象的类型
	 * @param entity 需要转换的实体对象，不能为null
	 * @return 转换后的Map对象，键为字符串类型，值为任意类型
	 */
	public static <T> Map<String, ?> convertEntity2Map(T entity) {
		return OBJECT_MAPPER.convertValue(entity, new TypeReference<>() {
		});
	}

}
