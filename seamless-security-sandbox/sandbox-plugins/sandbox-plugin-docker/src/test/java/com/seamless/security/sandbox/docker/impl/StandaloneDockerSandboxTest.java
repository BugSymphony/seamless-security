package com.seamless.security.sandbox.docker.impl;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import com.seamless.security.sandbox.core.ExecutionResult;
import com.seamless.security.sandbox.core.util.StringUtils;
import com.seamless.security.sandbox.docker.DockerSandbox;
import com.seamless.security.sandbox.docker.handle.StandaloneSandboxHandle;
import com.seamless.security.sandbox.docker.instance.ContainerInstance;
import com.seamless.security.sandbox.docker.instance.factory.DefaultDockerContainerFactory;
import com.seamless.security.sandbox.docker.instance.factory.DockerContainerFactory;
import com.seamless.security.sandbox.docker.spec.DockerSandboxSpec;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author William Qin
 **/
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class StandaloneDockerSandboxTest {

	private static final String IMAGE = "alpine:3.20";

	private DockerSandbox sandbox;

	private String createdWorkdir;

	@BeforeAll
	void beforeAll() throws Exception {
		DockerSandboxSpec spec = DockerSandboxSpec.builder()
			.image(IMAGE)
			.workspace("/sandbox")
			.cmd(new String[] { "sh", "-c", "sleep 600" })
			.build();
		DockerContainerFactory factory = new DefaultDockerContainerFactory();
		ContainerInstance containerInstance = factory.createInstance(spec);
		sandbox = new DockerSandbox(spec, containerInstance, new StandaloneSandboxHandle(containerInstance));
	}

	@AfterAll
	void afterAll() throws Exception {
		if (sandbox != null) {
			try {
				sandbox.clearWorkspace();
			}
			catch (Exception ignored) {
			}
			sandbox.close();
		}
	}

	@BeforeEach
	void setUp() throws Exception {
		sandbox.start();
		createdWorkdir = sandbox.createWorkspace();
		assertNotNull(createdWorkdir);
		assertTrue(createdWorkdir.startsWith("/sandbox/user-"));
	}

	@AfterEach
	void tearDown() throws Exception {
		try {
			sandbox.clearWorkspace();
		}
		catch (Exception e) {

		}
		sandbox.stop();
	}

	@Test
	void lifecycleTest() throws Exception {
		assertTrue(sandbox.isRunning(), "Sandbox should be running after start");

		sandbox.stop();
		assertFalse(sandbox.isRunning(), "Sandbox should not be running after stop");

		sandbox.start();
		assertTrue(sandbox.isRunning());
	}

	@Test
	void executeTest() throws Exception {
		ExecutionResult result = sandbox.execute("sh", "-c", "echo -n hello");
		assertEquals(0, result.exitCode(), "exit code should be 0");
		assertEquals("hello", result.stdout(), "stdout should contain 'hello'");
		assertFalse(StringUtils.hasText(result.stderr()), "stderr should be empty");
	}

	@Test
	void workspaceExistsTest() throws Exception {
		// 工作空间创建测试
		ExecutionResult testDir = sandbox.execute("sh", "-c", "test -d " + createdWorkdir);
		assertEquals(0, testDir.exitCode(), "workdir should exist in container");
	}

	@Test
	void copyTest() throws Exception {
		// 主机临时文件创建
		Path hostFile = Files.createTempFile("docker-sandbox-test-", ".txt");
		String content = "integration-test-" + System.currentTimeMillis();
		Files.writeString(hostFile, content);

		String containerPath = createdWorkdir + "/payload.txt";

		// 拷贝到容器
		sandbox.copyToSandbox(hostFile, containerPath);

		Path copyBack = Files.createTempFile("docker-sandbox-copyback-", ".txt");

		// 从容器拷贝到主机
		sandbox.copyFromSandbox(containerPath, copyBack);

		// 比较内容
		String readBack = Files.readString(copyBack);
		assertEquals(content, readBack);

		Files.deleteIfExists(hostFile);
		Files.deleteIfExists(copyBack);
	}

	@Test
	void clearWorkspaceTest() throws Exception {
		// 确认存在创建工作空间
		ExecutionResult exists = sandbox.execute("sh", "-c", "test -d " + createdWorkdir);
		assertEquals(0, exists.exitCode());

		// 清空
		sandbox.clearWorkspace();

		// 确认已删除
		ExecutionResult after = sandbox.execute("sh", "-c", "test -d " + createdWorkdir);
		assertNotEquals(0, after.exitCode(), "workspace should be removed after clearWorkspace");

		createdWorkdir = null;
	}

}