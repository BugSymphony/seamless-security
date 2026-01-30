package com.seamless.security.guardrail.dsl.spec;

import java.util.Map;

import com.fasterxml.jackson.core.type.TypeReference;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import com.seamless.security.guardrail.core.util.Assert;
import com.seamless.security.guardrail.dsl.util.ValueConverter;

/**
 * 配置规范对象
 *
 * @author William Qin
 **/
@Getter
@Setter
@ToString
public abstract class ConfigSpec {

	/**
	 * 名称
	 */
	protected String name;

	/**
	 * 配置
	 */
	protected Map<String, Object> config;

	public ConfigSpec(String name, Map<String, Object> config) {
		this.name = name;
		this.config = config;
	}

	public ConfigSpec() {
	}

	public <T> T require(String key, Class<T> type) {
		return require(key, type, false);
	}

	public <T> T require(String key, TypeReference<T> toValueTypeRef) {
		return require(key, toValueTypeRef, false);
	}

	public <T> T require(String key, Class<T> type, boolean throwIfNotExist) {
		Assert.hasText(key, "Param key can not be empty");
		Assert.notNull(type, "Param type can not be null");

		Object value = config.get(key);
		if (value == null) {
			if (throwIfNotExist) {
				throw new IllegalArgumentException("Missing required param: " + key);
			}
			return null;
		}

		return ValueConverter.convert(value, type);
	}

	public <T> T require(String key, TypeReference<T> toValueTypeRef, boolean throwIfNotExist) {
		Assert.hasText(key, "Param key can not be empty");
		Assert.notNull(toValueTypeRef, "Param toValueTypeRef can not be null");

		Object value = config.get(key);
		if (value == null) {
			if (throwIfNotExist) {
				throw new IllegalArgumentException("Missing required param: " + key);
			}
			return null;
		}

		return ValueConverter.convert(value, toValueTypeRef);
	}

	public <T> T optional(String key, Class<T> type, T defaultValue) {
		Assert.hasText(key, "Param key can not be empty");
		Assert.notNull(type, "Param type can not be null");
		Object value = config.get(key);
		return value == null ? defaultValue : ValueConverter.convert(value, type);
	}

	public <T> T optional(String key, TypeReference<T> toValueTypeRef) {
		Assert.hasText(key, "Param key can not be empty");
		Assert.notNull(toValueTypeRef, "Param toValueTypeRef can not be null");
		Object value = config.get(key);
		return value == null ? null : ValueConverter.convert(value, toValueTypeRef);
	}

}
