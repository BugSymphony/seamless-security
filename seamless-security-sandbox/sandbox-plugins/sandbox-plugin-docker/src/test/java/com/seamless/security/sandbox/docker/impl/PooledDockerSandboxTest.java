package com.seamless.security.sandbox.docker.impl;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.TimeoutException;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import com.seamless.security.sandbox.core.ExecutionResult;
import com.seamless.security.sandbox.core.Sandbox;
import com.seamless.security.sandbox.docker.DockerSandbox;
import com.seamless.security.sandbox.docker.instance.factory.DefaultDockerContainerFactory;
import com.seamless.security.sandbox.docker.pool.DockerSandboxPool;
import com.seamless.security.sandbox.docker.spec.DockerPoolSpec;
import com.seamless.security.sandbox.docker.spec.DockerSandboxSpec;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author William Qin
 **/
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class PooledDockerSandboxTest {

	private static final String IMAGE = "alpine:3.20";

	private static DockerSandboxSpec spec;

	private static DockerSandboxPool pool;

	@BeforeAll
	public static void setup() {
		spec = DockerSandboxSpec.builder()
			.image(IMAGE)
			.workspace("/sandbox-test")
			.pool(new DockerPoolSpec(1, 2, Duration.ofMinutes(5), Duration.ofSeconds(10), true))
			.reuse(true)
			.cmd(new String[] { "sh", "-c", "tail -f /dev/null" })
			.build();

		pool = new DockerSandboxPool("test-pool", spec, new DefaultDockerContainerFactory());
	}

	@AfterAll
	public static void teardown() {
		pool.shutdown();
	}

	@Test
	@Order(1)
	public void testAcquireAndReleaseSandbox() throws Exception {
		DockerSandbox sandbox = pool.acquire();
		// 借用时，真实容器已经启动
		assertTrue(sandbox.getInstance().isRunning());

		// start 前 sandbox 状态是未启动
		assertFalse(sandbox.isRunning());

		sandbox.start();

		// sandbox 状态完全启动
		assertTrue(sandbox.isRunning());

		sandbox.stop();

		// sandbox 状态停止
		assertFalse(sandbox.isRunning());

		// 虽然释放但是池中归还容器仍然在运行
		assertTrue(sandbox.getInstance().isRunning());
	}

	@Test
	@Order(2)
	public void testCreateAndClearWorkspace() throws Exception {
		Sandbox sandbox = pool.acquire();
		sandbox.start();

		String workspace = sandbox.createWorkspace();
		assertNotNull(workspace);
		assertTrue(workspace.contains("/sandbox-test/user-"));

		// 创建文件
		Path hostFile = Paths.get("/tmp/testfile-" + UUID.randomUUID());
		Files.writeString(hostFile, "hello docker");
		sandbox.copyToSandbox(hostFile, workspace + "/testfile.txt");

		// 从容器拷贝回本地
		Path copyBack = Paths.get("/tmp/testfile-copy-" + UUID.randomUUID());
		sandbox.copyFromSandbox(workspace + "/testfile.txt", copyBack);

		String content = Files.readString(copyBack);
		assertEquals("hello docker", content);

		sandbox.clearWorkspace();
		sandbox.stop();
	}

	@Test
	@Order(3)
	public void testExecuteCommand() throws Exception {
		Sandbox sandbox = pool.acquire();
		sandbox.start();

		ExecutionResult result = sandbox.execute("echo", "hello");
		assertEquals(0, result.exitCode());
		assertEquals("hello\n", result.stdout());

		sandbox.stop();
	}

	@Test
	@Order(4)
	public void testBorrowLimit() throws Exception {
		// 创建两个 sandbox 同时借用
		Sandbox sb1 = pool.acquire();
		Sandbox sb2 = pool.acquire();
		sb1.start();
		sb2.start();

		// 第三个 sandbox 超过 maxActive=2，应该超时
		assertThrows(TimeoutException.class, () -> pool.acquire(Duration.ofSeconds(2L)));

		sb1.stop();
		sb2.stop();
	}

}