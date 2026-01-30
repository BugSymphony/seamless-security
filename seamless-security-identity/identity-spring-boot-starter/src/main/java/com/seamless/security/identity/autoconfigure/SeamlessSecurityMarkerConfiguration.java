package com.seamless.security.identity.autoconfigure;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Seamless 模块自动配置
 *
 * @author William Qin
 **/
@Configuration(proxyBeanMethods = false)
public class SeamlessSecurityMarkerConfiguration {

	@Bean
	public Marker seamlessMarker() {
		return new Marker();
	}

	public static class Marker {

	}

}
