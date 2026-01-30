package com.seamless.security.sandbox.spring.autoconfig;

import org.springframework.beans.factory.SmartInitializingSingleton;

import com.seamless.security.sandbox.core.SandboxPoolManager;
import com.seamless.security.sandbox.docker.spec.DockerSandboxSpec;
import com.seamless.security.sandbox.spring.SandboxProperties;

/**
 * SandboxPool 自动注册器
 *
 * <p>
 * 在 Spring 容器完成所有单例 Bean 初始化后， 根据 {@link SandboxProperties} 自动注册 SandboxPool。
 * </p>
 *
 * @author William Qin
 **/
public class SandboxPoolRegistrar implements SmartInitializingSingleton {

	private final SandboxPoolManager poolManager;

	private final SandboxProperties properties;

	public SandboxPoolRegistrar(SandboxPoolManager poolManager, SandboxProperties properties) {
		this.poolManager = poolManager;
		this.properties = properties;
	}

	@Override
	public void afterSingletonsInstantiated() {
		registerDockerPools();
		registerLocalPools();
	}

	private void registerDockerPools() {
		if (properties.getDocker() == null) {
			return;
		}
		for (DockerSandboxSpec spec : properties.getDocker()) {
			// 存在 Sandbox Pool 配置，则池化
			spec.pool().ifPresent(pool -> {
				poolManager.register(spec.name(), spec);
			});
		}
	}

	private void registerLocalPools() {
		// 本地不支持池化
	}

}
