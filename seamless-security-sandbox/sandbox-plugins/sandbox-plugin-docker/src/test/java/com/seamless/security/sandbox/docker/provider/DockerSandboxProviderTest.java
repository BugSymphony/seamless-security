package com.seamless.security.sandbox.docker.provider;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.seamless.security.sandbox.core.Sandbox;
import com.seamless.security.sandbox.docker.spec.DockerSandboxSpec;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author William Qin
 **/
public class DockerSandboxProviderTest {

	private static final String IMAGE = "alpine:3.20";

	private DockerSandboxProvider provider;

	private DockerSandboxSpec spec;

	@BeforeEach
	void setUp() {
		provider = new DockerSandboxProvider();
		this.spec = DockerSandboxSpec.builder()
			.image(IMAGE)
			.workspace("/sandbox")
			.cmd(new String[] { "sh", "-c", "sleep 600" })
			.build();
	}

	@Test
	void lifecycleTest() throws Exception {
		try (Sandbox sandbox = provider.create(spec)) {
			sandbox.start();
			assertTrue(sandbox.isRunning(), "Sandbox should be running after start");

			sandbox.stop();
			assertFalse(sandbox.isRunning(), "Sandbox should not be running after stop");

			sandbox.start();
			assertTrue(sandbox.isRunning());
		}
	}

}
