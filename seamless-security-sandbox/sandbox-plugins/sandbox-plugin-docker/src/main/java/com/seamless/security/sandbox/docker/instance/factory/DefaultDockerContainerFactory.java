package com.seamless.security.sandbox.docker.instance.factory;

import java.util.Optional;

import com.github.dockerjava.api.model.HostConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;

import com.seamless.security.sandbox.core.util.Assert;
import com.seamless.security.sandbox.core.util.StringUtils;
import com.seamless.security.sandbox.docker.instance.ContainerInstance;
import com.seamless.security.sandbox.docker.instance.impl.DockerContainerInstance;
import com.seamless.security.sandbox.docker.spec.DockerSandboxSpec;
import com.seamless.security.sandbox.docker.spec.NetworkSpec;
import com.seamless.security.sandbox.docker.spec.ResourceSpec;
import com.seamless.security.sandbox.docker.spec.VolumeSpec;

/**
 * 默认的 Docker 容器工厂
 * <p>
 * 使用 Testcontainers 实现
 * </p>
 *
 * @author William Qin
 **/
public class DefaultDockerContainerFactory implements DockerContainerFactory {

	private static final Logger logger = LoggerFactory.getLogger(DefaultDockerContainerFactory.class);

	@Override
	public ContainerInstance createInstance(DockerSandboxSpec spec) throws Exception {
		Assert.notNull(spec, "DockerSandboxSpec must not be null");
		Assert.hasText(spec.getImage(), "DockerSandboxSpec image must not be null or empty");

		// 初始化容器
		GenericContainer<?> container = new GenericContainer<>(DockerImageName.parse(spec.getImage()));

		// 设置工作目录
		Optional.ofNullable(spec.getWorkspace())
			.filter(StringUtils::hasText)
			.ifPresent(container::withWorkingDirectory);

		// 设置启动命令
		Optional.ofNullable(spec.getCmd()).filter(cmd -> cmd.length > 0).ifPresent(container::withCommand);

		// 设置环境变量
		Optional.ofNullable(spec.getEnv())
			.filter(env -> !env.isEmpty())
			.ifPresent(env -> env.forEach(container::withEnv));

		// 设置卷映射
		Optional.ofNullable(spec.getVolume())
			.map(VolumeSpec::mappings)
			.filter(mappings -> !mappings.isEmpty())
			.ifPresent(mappings -> mappings.forEach(container::withFileSystemBind));

		// 设置网络策略
		Optional.ofNullable(spec.getNetwork())
			.map(NetworkSpec::network)
			.filter(StringUtils::hasText)
			.ifPresent(container::withNetworkMode);

		// 设置资源限制（CPU & 内存）
		ResourceSpec resource = spec.getResource();
		container.withCreateContainerCmdModifier(cmd -> {
			HostConfig hostConfig = cmd.getHostConfig() == null ? new HostConfig() : cmd.getHostConfig();
			if (resource.cpu() > 0) {
				hostConfig.withCpuCount(resource.cpu());
			}
			if (resource.memory() > 0) {
				hostConfig.withMemory(resource.memory());
			}
			cmd.withHostConfig(hostConfig);
		});

		// 配置容器复用
		Optional.ofNullable(spec.getReuse()).ifPresent(reuse -> container.withReuse(reuse));

		// 启动容器
		container.start();
		logger.info("Started container id={}", container.getContainerId());
		return new DockerContainerInstance(container);
	}

}
