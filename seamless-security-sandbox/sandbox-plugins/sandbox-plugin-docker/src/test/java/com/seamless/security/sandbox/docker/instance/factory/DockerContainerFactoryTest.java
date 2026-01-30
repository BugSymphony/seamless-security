package com.seamless.security.sandbox.docker.instance.factory;

import java.util.Map;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import com.seamless.security.sandbox.core.ExecutionResult;
import com.seamless.security.sandbox.docker.instance.ContainerInstance;
import com.seamless.security.sandbox.docker.instance.impl.DockerContainerInstance;
import com.seamless.security.sandbox.docker.spec.DockerSandboxSpec;
import com.seamless.security.sandbox.docker.spec.NetworkSpec;
import com.seamless.security.sandbox.docker.spec.ResourceSpec;
import com.seamless.security.sandbox.docker.spec.VolumeSpec;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author William Qin
 **/
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class DockerContainerFactoryTest {

	private static final String IMAGE = "alpine:3.20";

	private DockerContainerFactory factory;

	private ContainerInstance instance;

	@BeforeAll
	void setupProvider() throws Exception {
		factory = new DefaultDockerContainerFactory();

		DockerSandboxSpec spec = DockerSandboxSpec.builder()
			.image(IMAGE)
			.cmd(new String[] { "sleep", "60" })
			.env(Map.of("TEST_ENV", "VALUE"))
			.volume(VolumeSpec.empty())
			.network(NetworkSpec.defaultNetwork())
			.resource(ResourceSpec.of(1, 64 * 1024 * 1024))
			.build();

		instance = factory.createInstance(spec);
	}

	@Test
	void testCreateContainerInstance() throws Exception {
		assertNotNull(instance);
		assertTrue(instance.isRunning(), "Container should be running");
		assertEquals(IMAGE, instance.getImage());

		// 验证环境变量
		DockerContainerInstance dockerInstance = (DockerContainerInstance) instance;
		ExecutionResult result = dockerInstance.execute("printenv", "TEST_ENV");
		assertEquals(0, result.exitCode());
		assertEquals("VALUE\n", result.stdout());
	}

}
