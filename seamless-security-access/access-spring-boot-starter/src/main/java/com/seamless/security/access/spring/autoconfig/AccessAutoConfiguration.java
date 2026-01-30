package com.seamless.security.access.spring.autoconfig;

import java.util.List;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.seamless.security.access.core.filter.engine.DataFilterEngine;
import com.seamless.security.access.core.filter.engine.DefaultDataFilterEngine;
import com.seamless.security.access.core.filter.provider.DataFilterProvider;
import com.seamless.security.access.core.policy.context.impl.ExpressionPolicyContext;
import com.seamless.security.access.core.policy.context.provider.PolicyContextProvider;
import com.seamless.security.access.core.policy.service.InMemoryPolicyDetailsService;
import com.seamless.security.access.core.policy.service.PolicyDetailsService;

/**
 * @author William Qin
 **/
@Configuration(proxyBeanMethods = false)
public class AccessAutoConfiguration {

	@Bean
	@ConditionalOnMissingBean
	public PolicyDetailsService policyDetailsService() {
		return new InMemoryPolicyDetailsService();
	}

	@ConditionalOnMissingBean
	@Bean
	public PolicyContextProvider nullPolicyContextProvider() {
		return () -> ExpressionPolicyContext.simpleBuilder().build();
	}

	@Bean
	@ConditionalOnBean(DataFilterProvider.class)
	public DataFilterEngine dataFilterEngine(List<DataFilterProvider> providers,
			ObjectProvider<PolicyContextProvider> policyContextProvider, PolicyDetailsService policyDetailsService) {

		return new DefaultDataFilterEngine(policyDetailsService, policyContextProvider.getIfAvailable(), providers);
	}

}
