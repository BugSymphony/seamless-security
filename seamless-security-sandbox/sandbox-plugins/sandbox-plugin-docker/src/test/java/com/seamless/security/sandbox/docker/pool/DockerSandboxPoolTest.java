package com.seamless.security.sandbox.docker.pool;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.testcontainers.DockerClientFactory;

import com.seamless.security.sandbox.docker.instance.ContainerInstance;
import com.seamless.security.sandbox.docker.instance.factory.DefaultDockerContainerFactory;
import com.seamless.security.sandbox.docker.instance.factory.DockerContainerFactory;
import com.seamless.security.sandbox.docker.spec.DockerPoolSpec;
import com.seamless.security.sandbox.docker.spec.DockerSandboxSpec;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * @author William Qin
 **/
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class DockerSandboxPoolTest {

	static final String IMAGE = "alpine:3.20";

	private DockerSandboxSpec spec;

	private DockerContainerFactory factory;

	@BeforeAll
	void beforeAll() {
		// 确保 Docker 可用，否则跳过所有测试
		if (!DockerClientFactory.instance().isDockerAvailable()) {
			assumeTrue(false, "Docker is not available; skip DockerSandboxPool integration tests.");
		}
		factory = new DefaultDockerContainerFactory();
	}

	private DockerSandboxSpec createSpec(String image, int minIdle, int maxActive, Duration idleTimeout,
			Duration healthInterval, boolean preWarm) {
		DockerPoolSpec poolSpec = new DockerPoolSpec(minIdle, maxActive, idleTimeout, healthInterval, preWarm);
		return DockerSandboxSpec.builder()
			.image(image)
			.reuse(true) // 必须为true
			.cmd(new String[] { "sh", "-c", "sleep 600" })
			.pool(poolSpec)
			.build();
	}

	/**
	 * 测试预热
	 */
	@Test
	void testPreWarmCreatesMinIdle() throws Exception {
		DockerSandboxSpec spec = createSpec(IMAGE, 2, 4, Duration.ofSeconds(30), Duration.ofSeconds(10), true);
		try (DockerSandboxPool pool = new DockerSandboxPool("prewarm-pool", spec, factory)) {
			Thread.sleep(1500);
			int idle = pool.totalIdle();
			assertTrue(idle >= 2, "Expected at least minIdle created, but idle=" + idle);
		}
	}

	/**
	 * 测试借出和释放实例计数
	 */
	@Test
	void testBorrowReleaseCounts() throws Exception {
		DockerSandboxSpec spec = createSpec(IMAGE, 1, 2, Duration.ofSeconds(30), Duration.ofSeconds(10), true);
		try (DockerSandboxPool pool = new DockerSandboxPool("borrow-release-pool", spec, factory)) {
			Thread.sleep(800);
			int beforeIdle = pool.totalIdle();
			assertTrue(beforeIdle >= 1);

			ContainerInstance inst = pool.borrowInternal(2000);
			assertNotNull(inst);
			assertEquals(1, pool.totalActive(), "active should be 1 after borrow");
			assertTrue(pool.totalIdle() >= 0);

			pool.releaseInternal(inst.getId());
			Thread.sleep(200);
			assertEquals(0, pool.totalActive(), "active should be 0 after release");
			assertTrue(pool.totalIdle() >= 1, "idle should be at least 1 after release");
		}
	}

	/**
	 * 测试并发借出实例 ，maxActive =2 , 并发执行，第三个超时
	 */
	@Test
	void testMaxActiveEnforced() throws Exception {
		final int maxActive = 2;
		DockerSandboxSpec spec = createSpec(IMAGE, 0, maxActive, Duration.ofSeconds(30), Duration.ofSeconds(10), false);

		ExecutorService exec = Executors.newFixedThreadPool(4);
		try (DockerSandboxPool pool = new DockerSandboxPool("borrow-release-pool", spec, factory)) {
			List<Future<ContainerInstance>> futures = new ArrayList<>();
			// 并行借用2个实例
			for (int i = 0; i < maxActive; i++) {
				futures.add(exec.submit(() -> pool.borrowInternal(2000)));
			}
			List<ContainerInstance> grabbed = new ArrayList<>();
			for (Future<ContainerInstance> f : futures) {
				ContainerInstance p = f.get(5, TimeUnit.SECONDS);
				assertNotNull(p);
				grabbed.add(p);
			}

			// 现在第三个借用应该超时
			Future<?> third = exec.submit(() -> {
				try {
					pool.borrowInternal(1000);
					return "got";
				}
				catch (TimeoutException te) {
					return "timeout";
				}
				catch (InterruptedException ie) {
					Thread.currentThread().interrupt();
					return "interrupt";
				}
			});

			Object res = third.get(5, TimeUnit.SECONDS);
			assertEquals("timeout", res, "third borrower should timeout when maxActive reached");

			for (ContainerInstance p : grabbed) {
				pool.releaseInternal(p.getId());
			}

			Thread.sleep(300);
			assertEquals(0, pool.totalActive());
			assertTrue(pool.totalIdle() >= 0);
		}
	}

	/**
	 * 测试释放一个已销毁的实例
	 */
	@Test
	void testReleaseDestroyedTriggersEnsureMinIdle() throws Exception {
		DockerSandboxSpec spec = createSpec(IMAGE, 1, 2, Duration.ofSeconds(5), Duration.ofSeconds(1), true);

		try (DockerSandboxPool pool = new DockerSandboxPool("replace-pool", spec, factory)) {
			Thread.sleep(1200);
			assertTrue(pool.totalIdle() >= 1);

			ContainerInstance inst = pool.borrowInternal(2000);
			assertNotNull(inst);

			// 模拟实例变得不健康：直接摧毁代理
			inst.stop();
			// 释放执行 destroyInstanceAsync(instance)与 ensureMinIdleAsync();
			pool.releaseInternal(inst.getId());

			// 给出一些时间让ensureMinIdleAsync生成替换
			Thread.sleep(2000);

			assertTrue(pool.totalIdle() >= 1, "pool should have replenished minIdle after destroyed release");
		}
	}

}
