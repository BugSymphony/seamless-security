package com.seamless.security.sandbox.spring.autoconfig;

import org.springframework.aop.framework.autoproxy.DefaultAdvisorAutoProxyCreator;
import org.springframework.aop.support.DefaultPointcutAdvisor;
import org.springframework.aop.support.annotation.AnnotationMatchingPointcut;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.seamless.security.sandbox.core.SandboxPoolManager;
import com.seamless.security.sandbox.core.resolver.SandboxResolver;
import com.seamless.security.sandbox.spring.SandboxProperties;
import com.seamless.security.sandbox.spring.annotation.Sandboxed;
import com.seamless.security.sandbox.spring.aop.SandboxedMethodInterceptor;
import com.seamless.security.sandbox.spring.inject.SandboxInjectionPostProcessor;
import com.seamless.security.sandbox.spring.registry.SandboxResourceRegistry;

/**
 * Sandbox 自动配置
 *
 * @author William Qin
 **/
@ConditionalOnProperty(prefix = "seamless.sandbox", name = "enabled", havingValue = "true", matchIfMissing = true)
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties({ SandboxProperties.class })
public class SandboxAutoConfiguration {

	@Bean
	public SandboxPoolManager sandboxPoolManager() {
		return new SandboxPoolManager();
	}

	@Bean
	public SandboxPoolRegistrar sandboxPoolRegistrar(SandboxPoolManager poolManager, SandboxProperties properties) {
		return new SandboxPoolRegistrar(poolManager, properties);
	}

	@Bean
	public SandboxResourceRegistry sandboxResourceRegistry() {
		return new SandboxResourceRegistry();
	}

	@Bean
	public SandboxResolver sandboxResolver() {
		return new SandboxResolver();
	}

	@Bean
	public SandboxInjectionPostProcessor sandboxInjectionPostProcessor(SandboxPoolManager poolManager,
			SandboxResolver resolver, SandboxResourceRegistry registry) {
		return new SandboxInjectionPostProcessor(registry, poolManager, resolver);
	}

	@Bean
	public DefaultPointcutAdvisor sandboxAdvisor(SandboxResourceRegistry registry) {
		return new DefaultPointcutAdvisor(new AnnotationMatchingPointcut(null, Sandboxed.class),
				new SandboxedMethodInterceptor(registry));
	}

	@Bean
	public DefaultAdvisorAutoProxyCreator autoProxyCreator() {
		DefaultAdvisorAutoProxyCreator creator = new DefaultAdvisorAutoProxyCreator();
		creator.setProxyTargetClass(true); // 强制 CGLIB
		return creator;
	}

}
