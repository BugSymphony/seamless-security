package com.seamless.security.sandbox.docker.provider;

import java.util.Objects;

import org.kohsuke.MetaInfServices;

import com.seamless.security.sandbox.core.SandboxType;
import com.seamless.security.sandbox.core.provider.SandboxPoolProvider;
import com.seamless.security.sandbox.docker.instance.factory.DefaultDockerContainerFactory;
import com.seamless.security.sandbox.docker.instance.factory.DockerContainerFactory;
import com.seamless.security.sandbox.docker.pool.DockerSandboxPool;
import com.seamless.security.sandbox.docker.spec.DockerSandboxSpec;

/**
 * Docker 沙箱池提供者
 *
 * @author William Qin
 **/
@MetaInfServices(SandboxPoolProvider.class)
public class DockerSandboxPoolProvider implements SandboxPoolProvider<DockerSandboxPool, DockerSandboxSpec> {

	private final DockerContainerFactory dockerContainerFactory;

	public DockerSandboxPoolProvider() {
		this(new DefaultDockerContainerFactory());
	}

	public DockerSandboxPoolProvider(DockerContainerFactory dockerContainerFactory) {
		this.dockerContainerFactory = Objects.requireNonNull(dockerContainerFactory,
				"dockerContainerFactory must not be empty.");
	}

	@Override
	public SandboxType type() {
		return SandboxType.DOCKER;
	}

	@Override
	public DockerSandboxPool create(DockerSandboxSpec spec) throws Exception {
		return new DockerSandboxPool(spec.getImage(), spec, dockerContainerFactory);
	}

}
