package com.seamless.security.access.jpa.autoconfig;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.JpaRepository;

import com.seamless.security.access.core.filter.provider.DataFilterProvider;
import com.seamless.security.access.jpa.JpaDataFilterProvider;

/**
 * @author William Qin
 **/
@ConditionalOnClass(JpaRepository.class)
@AutoConfiguration
@Configuration(proxyBeanMethods = false)
public class JpaAccessAutoConfiguration {

	@Bean
	public DataFilterProvider jpaDataFilterProvider() {
		return new JpaDataFilterProvider();
	}

}
