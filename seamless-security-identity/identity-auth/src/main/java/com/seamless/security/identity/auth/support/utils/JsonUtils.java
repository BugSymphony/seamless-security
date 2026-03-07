package com.seamless.security.identity.auth.support.utils;

import java.io.InputStream;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springframework.util.StringUtils;

/**
 * @author William Qin
 **/
public class JsonUtils {

	private static final ObjectMapper OBJECT_MAPPER = createObjectMapper();

	private static ObjectMapper createObjectMapper() {
		ObjectMapper objectMapper = new ObjectMapper();
		objectMapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
		objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL); // 忽略空值
		return objectMapper;
	}

	public static String toJson(Object obj) {
		if (obj == null) {
			return null;
		}
		try {
			return OBJECT_MAPPER.writeValueAsString(obj);
		}
		catch (Throwable e) {
			throw new RuntimeException("JSON object conversion failed: " + e.getMessage(), e);
		}
	}

	public static <T> T toObject(InputStream content, Class<T> clazz) {
		if (content == null) {
			return null;
		}
		try {
			return OBJECT_MAPPER.readValue(content, clazz);
		}
		catch (Throwable e) {
			throw new RuntimeException("JSON object conversion failed: " + e.getMessage(), e);
		}
	}

	public static <T> T toObject(String json, Class<T> clazz) {
		if (!StringUtils.hasText(json)) {
			return null;
		}
		try {
			return OBJECT_MAPPER.readValue(json, clazz);
		}
		catch (Throwable e) {
			throw new RuntimeException("JSON object conversion failed: " + e.getMessage(), e);
		}
	}

	public static <T> T toObject(String json, TypeReference<T> type) {
		if (!StringUtils.hasText(json)) {
			return null;
		}
		try {
			return OBJECT_MAPPER.readValue(json, type);
		}
		catch (Throwable e) {
			throw new RuntimeException("JSON object conversion failed: " + e.getMessage(), e);
		}
	}

}