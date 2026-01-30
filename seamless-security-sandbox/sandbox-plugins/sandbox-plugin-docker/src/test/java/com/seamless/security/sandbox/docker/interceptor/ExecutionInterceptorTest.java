package com.seamless.security.sandbox.docker.interceptor;

import java.util.Set;

import org.junit.jupiter.api.Test;

import com.seamless.security.sandbox.core.exception.SandboxException;
import com.seamless.security.sandbox.core.interceptor.DefaultExecutionInterceptor;
import com.seamless.security.sandbox.core.interceptor.ExecutionInterceptor;
import com.seamless.security.sandbox.docker.DockerSandbox;
import com.seamless.security.sandbox.docker.provider.DockerSandboxProvider;
import com.seamless.security.sandbox.docker.spec.DockerSandboxSpec;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author William Qin
 **/
public class ExecutionInterceptorTest {

	private static final String IMAGE = "alpine:3.20";

	private DockerSandboxProvider provider = new DockerSandboxProvider();

	private DockerSandboxSpec spec = DockerSandboxSpec.builder()
		.image(IMAGE)
		.workspace("/sandbox")
		.cmd(new String[] { "sh", "-c", "sleep 600" })
		.build();

	;

	private Set<String> deny = Set.of("rm");

	private ExecutionInterceptor interceptor = new DefaultExecutionInterceptor(deny);

	@Test
	void testDenyCommands() throws Exception {
		DockerSandbox sandbox = provider.create(spec);
		sandbox.setExecutionInterceptor(interceptor);
		try (sandbox) {
			SandboxException ex = assertThrows(SandboxException.class, () -> sandbox.execute("rm", "-rf", "/"));
			assertTrue(ex.getMessage().contains("Command not allowed"));
		}
	}

}
