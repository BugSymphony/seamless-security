package com.seamless.security.sandbox.docker.provider;

import java.util.Objects;

import org.kohsuke.MetaInfServices;

import com.seamless.security.sandbox.core.SandboxType;
import com.seamless.security.sandbox.core.provider.SandboxProvider;
import com.seamless.security.sandbox.docker.DockerSandbox;
import com.seamless.security.sandbox.docker.handle.StandaloneSandboxHandle;
import com.seamless.security.sandbox.docker.instance.ContainerInstance;
import com.seamless.security.sandbox.docker.instance.factory.DefaultDockerContainerFactory;
import com.seamless.security.sandbox.docker.instance.factory.DockerContainerFactory;
import com.seamless.security.sandbox.docker.spec.DockerSandboxSpec;

/**
 * Docker 沙箱提供商
 *
 * @author William Qin
 **/
@MetaInfServices(SandboxProvider.class)
public class DockerSandboxProvider implements SandboxProvider<DockerSandbox, DockerSandboxSpec> {

	private final DockerContainerFactory dockerContainerFactory;

	public DockerSandboxProvider() {
		this(new DefaultDockerContainerFactory());
	}

	public DockerSandboxProvider(DockerContainerFactory dockerContainerFactory) {
		this.dockerContainerFactory = Objects.requireNonNull(dockerContainerFactory,
				"dockerContainerFactory must not be empty.");
	}

	@Override
	public SandboxType type() {
		return SandboxType.DOCKER;
	}

	@Override
	public DockerSandbox create(DockerSandboxSpec spec) throws Exception {
		ContainerInstance instance = dockerContainerFactory.createInstance(spec);
		return new DockerSandbox(spec, instance, new StandaloneSandboxHandle(instance));
	}

}
