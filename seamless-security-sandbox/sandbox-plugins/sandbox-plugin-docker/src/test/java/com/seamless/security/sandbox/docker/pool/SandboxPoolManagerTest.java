package com.seamless.security.sandbox.docker.pool;

import java.time.Duration;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import com.seamless.security.sandbox.core.SandboxPoolManager;
import com.seamless.security.sandbox.docker.DockerSandbox;
import com.seamless.security.sandbox.docker.spec.DockerPoolSpec;
import com.seamless.security.sandbox.docker.spec.DockerSandboxSpec;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author William Qin
 **/
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class SandboxPoolManagerTest {

	private static final String IMAGE = "alpine:3.20";

	private SandboxPoolManager sandboxPoolManager;

	@BeforeAll
	void setUp() {
		sandboxPoolManager = new SandboxPoolManager();
		sandboxPoolManager.register("test",
				DockerSandboxSpec.builder()
					.image(IMAGE)
					.workspace("/sandbox-test")
					.pool(new DockerPoolSpec(1, 2, Duration.ofMinutes(5), Duration.ofSeconds(10), true))
					.reuse(true)
					.cmd(new String[] { "sh", "-c", "tail -f /dev/null" })
					.build());
	}

	@AfterAll
	void afterAll() throws Exception {
		sandboxPoolManager.close();
		assertEquals(0, sandboxPoolManager.listPools().size());
	}

	@Test
	public void testAcquireAndReleaseSandbox() throws Exception {
		DockerSandbox sandbox = sandboxPoolManager.acquire("test");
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

		// 通过sandboxPoolManager释放，真实容器仍然存在
		sandboxPoolManager.release("test", sandbox);
		assertTrue(sandbox.getInstance().isRunning());

		// 卸载，真实容器停止
		sandboxPoolManager.unregister("test");
		assertFalse(sandbox.isRunning());
	}

}
