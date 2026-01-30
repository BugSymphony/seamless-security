package com.seamless.security.guardrail.dsl.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 值转换工具类
 *
 * @author William Qin
 **/
public class ValueConverter {

	private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

	private ValueConverter() {
	}

	public static <T> T convert(Object fromValue, Class<T> type) {
		return OBJECT_MAPPER.convertValue(fromValue, type);
	}

	public static <T> T convert(Object fromValue, TypeReference<T> toValueTypeRef) {
		return OBJECT_MAPPER.convertValue(fromValue, toValueTypeRef);
	}

}
