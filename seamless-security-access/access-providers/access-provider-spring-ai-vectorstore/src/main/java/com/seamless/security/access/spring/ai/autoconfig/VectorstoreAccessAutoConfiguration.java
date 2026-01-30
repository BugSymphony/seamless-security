package com.seamless.security.access.spring.ai.autoconfig;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.seamless.security.access.spring.ai.VectorstoreDataFilterProvider;

/**
 * @author William Qin
 **/
@AutoConfiguration
@Configuration(proxyBeanMethods = false)
public class VectorstoreAccessAutoConfiguration {

	@Bean
	public VectorstoreDataFilterProvider vectorstoreDataFilterProvider() {
		return new VectorstoreDataFilterProvider();
	}

}
