package com.seamless.security.sandbox.docker.spec;

import java.util.Map;

/**
 * 卷配置
 *
 * @param mappings 卷映射
 * @author William Qin
 */
public record VolumeSpec(Map<String, String> mappings) {

	public static VolumeSpec empty() {
		return new VolumeSpec(Map.of());
	}

	public static VolumeSpec of(Map<String, String> mappings) {
		return new VolumeSpec(mappings);
	}

	public static VolumeSpec of(String host, String container) {
		return new VolumeSpec(Map.of(host, container));
	}
}