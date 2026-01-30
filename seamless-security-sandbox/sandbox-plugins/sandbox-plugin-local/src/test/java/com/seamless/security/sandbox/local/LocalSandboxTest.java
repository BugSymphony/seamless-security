package com.seamless.security.sandbox.local;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.seamless.security.sandbox.core.ExecutionResult;
import com.seamless.security.sandbox.core.exception.SandboxException;
import com.seamless.security.sandbox.core.interceptor.DefaultExecutionInterceptor;
import com.seamless.security.sandbox.core.interceptor.ExecutionInterceptor;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author William Qin
 **/
public class LocalSandboxTest {

	@TempDir
	Path tmpDir;

	LocalSandbox sandbox;

	ExecutionInterceptor interceptor;

	@BeforeEach
	void setup() throws Exception {
		LocalSandboxSpec spec = LocalSandboxSpec.builder()
			.workspace(tmpDir.toString())
			.defaultTimeout(Duration.ofSeconds(5))
			.environment(Map.of("FOO", "BAR"))
			.ioThreads(2)
			.build();
		interceptor = new DefaultExecutionInterceptor(Set.of("rm"));
		sandbox = new LocalSandbox(spec);
		sandbox.setExecutionInterceptor(interceptor);
		sandbox.start();
	}

	@AfterEach
	void tearDown() throws Exception {
		if (sandbox != null)
			sandbox.close();
	}

	@Test
	void testWorkspaceLifecycle() throws Exception {
		String ws = sandbox.createWorkspace();
		assertTrue(Files.exists(Paths.get(ws)));
		sandbox.clearWorkspace();
		assertThrows(SandboxException.class, () -> sandbox.ensureWorkspace());
	}

	@Test
	void testCopyToAndFromSandbox() throws Exception {
		Path localFile = tmpDir.resolve("input.txt");
		Files.writeString(localFile, "hello sandbox");

		sandbox.createWorkspace();
		sandbox.copyToSandbox(localFile, "data/input.txt");

		Path outputFile = tmpDir.resolve("output.txt");
		sandbox.copyFromSandbox("data/input.txt", outputFile);

		assertTrue(Files.exists(outputFile));
		assertEquals("hello sandbox", Files.readString(outputFile));
	}

	@Test
	void testExecuteSuccess() throws Exception {
		sandbox.createWorkspace();
		ExecutionResult r = sandbox.execute("bash", "-c", "echo hello");
		assertTrue(r.isSuccess());
		assertTrue(r.stdout().contains("hello"));
	}

	@Test
	void testExecuteTimeout() throws Exception {
		sandbox.createWorkspace();
		ExecutionResult r = sandbox.execute(List.of("bash", "-c", "sleep 2"), Duration.ofMillis(100), Map.of());
		assertNotEquals(0, r.exitCode());
	}

	@Test
	void testEnvironmentVariables() throws Exception {
		sandbox.createWorkspace();
		ExecutionResult r = sandbox.execute(List.of("bash", "-c", "echo $FOO"), Duration.ofSeconds(2),
				Map.of("FOO", "OVERRIDE"));
		assertTrue(r.stdout().trim().equals("OVERRIDE"));
	}

	@Test
	void testDenyCommands() throws Exception {
		sandbox.createWorkspace();
		SandboxException ex = assertThrows(SandboxException.class, () -> sandbox.execute("rm", "-rf", "/"));
		assertTrue(ex.getMessage().contains("Command not allowed"));
	}

	@Test
	void testStartStop() throws Exception {
		sandbox.stop();
		assertFalse(sandbox.isRunning());
		sandbox.start();
		assertTrue(sandbox.isRunning());
	}

}
