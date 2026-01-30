package com.seamless.security.sandbox.docker.instance.impl;

import java.nio.file.Files;
import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testcontainers.containers.Container;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.MountableFile;

import com.seamless.security.sandbox.core.ExecutionResult;
import com.seamless.security.sandbox.core.util.Assert;
import com.seamless.security.sandbox.docker.instance.ContainerInstance;

/**
 * Docker 容器实例的 Testcontainers 实现
 *
 * @author William Qin
 **/
public class DockerContainerInstance implements ContainerInstance {

	private static final Logger logger = LoggerFactory.getLogger(DockerContainerInstance.class);

	private final GenericContainer<?> container;

	private String id;

	private String image;

	public DockerContainerInstance(GenericContainer<?> container) {
		Assert.notNull(container, "container must not be null");
		this.container = container;
		if (container.isRunning()) {
			this.id = container.getContainerId();
		}
		this.image = container.getDockerImageName();
	}

	@Override
	public String getId() {
		return id;
	}

	@Override
	public String getImage() {
		return image;
	}

	@Override
	public void start() throws Exception {
		if (!container.isRunning()) {
			container.start();
			this.id = container.getContainerId();
			logger.info("Started container id={}", this.id);
		}
	}

	@Override
	public void stop() throws Exception {
		if (container.isRunning()) {
			container.stop();
			logger.info("Stopped container id={}", this.id);
		}
	}

	@Override
	public boolean isRunning() {
		return container.isRunning();
	}

	@Override
	public ExecutionResult execute(String... command) throws Exception {
		Assert.notEmpty(command, "Command must not be empty");
		Container.ExecResult result = container.execInContainer(command);
		return new ExecutionResult(result.getExitCode(), result.getStdout(), result.getStderr());
	}

	@Override
	public void copyToContainer(Path hostPath, String containerPath) throws Exception {
		Assert.state(hostPath != null && Files.exists(hostPath), "Host path does not exist: " + hostPath);
		Assert.hasText(containerPath, "Container path must not be empty");
		container.copyFileToContainer(MountableFile.forHostPath(hostPath), containerPath);

	}

	@Override
	public void copyFromContainer(String containerPath, Path hostTargetPath) throws Exception {
		Assert.hasText(containerPath, "Container path must not be empty");
		Assert.notNull(hostTargetPath, "Host target path must not be null");
		container.copyFileFromContainer(containerPath, hostTargetPath.toFile().getAbsolutePath());
	}

}
