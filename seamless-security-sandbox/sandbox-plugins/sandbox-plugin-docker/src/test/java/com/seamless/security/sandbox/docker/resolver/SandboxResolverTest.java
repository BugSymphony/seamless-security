package com.seamless.security.sandbox.docker.resolver;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import com.seamless.security.sandbox.core.Sandbox;
import com.seamless.security.sandbox.core.resolver.SandboxResolver;
import com.seamless.security.sandbox.docker.spec.DockerSandboxSpec;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author William Qin
 **/
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class SandboxResolverTest {

	private static final String IMAGE = "alpine:3.20";

	private SandboxResolver sandboxResolver;

	private DockerSandboxSpec spec;

	@BeforeAll
	void setUp() {
		sandboxResolver = new SandboxResolver();
		this.spec = DockerSandboxSpec.builder()
			.image(IMAGE)
			.workspace("/sandbox")
			.cmd(new String[] { "sh", "-c", "sleep 600" })
			.build();
	}

	@Test
	void lifecycleTest() throws Exception {
		try (Sandbox sandbox = sandboxResolver.resolve(spec)) {
			sandbox.start();
			assertTrue(sandbox.isRunning(), "Sandbox should be running after start");

			sandbox.stop();
			assertFalse(sandbox.isRunning(), "Sandbox should not be running after stop");

			sandbox.start();
			assertTrue(sandbox.isRunning());
		}
	}

}
