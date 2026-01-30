package com.seamless.security.sandbox.spring.inject;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.util.ReflectionUtils;

import com.seamless.security.sandbox.core.Sandbox;
import com.seamless.security.sandbox.core.SandboxPoolManager;
import com.seamless.security.sandbox.core.resolver.SandboxResolver;
import com.seamless.security.sandbox.spring.annotation.SandboxResource;
import com.seamless.security.sandbox.spring.proxy.supplier.PooledSandboxSupplier;
import com.seamless.security.sandbox.spring.proxy.SandboxProxy;
import com.seamless.security.sandbox.spring.registry.SandboxResourceRegistry;
import com.seamless.security.sandbox.spring.proxy.supplier.SandboxSupplier;

/**
 * Sandbox 资源注入处理器
 *
 * @author William Qin
 **/
public class SandboxInjectionPostProcessor implements BeanPostProcessor {

	private final SandboxResourceRegistry registry;

	private final SandboxPoolManager poolManager;

	private final SandboxResolver resolver;

	public SandboxInjectionPostProcessor(SandboxResourceRegistry registry, SandboxPoolManager poolManager,
			SandboxResolver resolver) {
		this.registry = registry;
		this.poolManager = poolManager;
		this.resolver = resolver;
	}

	@Override
	public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
		ReflectionUtils.doWithFields(bean.getClass(), field -> {

			SandboxResource resource = field.getAnnotation(SandboxResource.class);
			if (resource == null)
				return;

			SandboxSupplier supplier = createSupplier(resource);

			SandboxProxy handler = new SandboxProxy(supplier);
			Sandbox proxy = SandboxProxy.create(handler);

			field.setAccessible(true);
			field.set(bean, proxy);

			registry.register(bean, handler);
		});

		return bean;
	}

	private SandboxSupplier createSupplier(SandboxResource resource) {
		if (resource.provisioning() == SandboxResource.Provisioning.POOLED) {
			return new PooledSandboxSupplier(poolManager, resource.pool());
		}
		else if (resource.provisioning() == SandboxResource.Provisioning.STANDALONE) {
			// TODO: 暂时忽略 Standalone 模式
			// return resolver.resolve(resource.spec());
		}
		return new PooledSandboxSupplier(poolManager, resource.pool());
	}

}