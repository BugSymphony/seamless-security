package com.seamless.security.sandbox.core;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.locks.ReentrantLock;

import com.seamless.security.sandbox.core.exception.SandboxException;
import com.seamless.security.sandbox.core.provider.SandboxPoolProvider;
import com.seamless.security.sandbox.core.resolver.SandboxPoolResolver;
import com.seamless.security.sandbox.core.spec.SandboxSpec;
import com.seamless.security.sandbox.core.util.Assert;

/**
 * 池化沙箱管理器
 *
 * <p>
 * 池化沙箱的全局管理器，负责 {@link SandboxPool} 的注册、查找、 生命周期管理以及统一的资源访问入口。
 * </p>
 *
 * @author William Qin
 **/
public class SandboxPoolManager implements AutoCloseable {

	private final SandboxPoolResolver sandboxPoolResolver;

	/**
	 * 沙箱池注册表（poolName -> SandboxPool）
	 */
	private final Map<String, SandboxPool> pools = new ConcurrentHashMap<>();

	private final ReentrantLock lock = new ReentrantLock();

	public SandboxPoolManager() {
		this.sandboxPoolResolver = new SandboxPoolResolver();
	}

	public SandboxPoolManager(List<SandboxPoolProvider> providers) {
		Assert.notEmpty(providers, "SandboxPoolProviders must not be empty");
		this.sandboxPoolResolver = new SandboxPoolResolver(providers);
	}

	/**
	 * 注册 SandboxPool
	 * @param poolName 沙箱池名称（全局唯一）
	 * @param spec 沙箱池规范
	 */
	public void register(String poolName, SandboxSpec spec) {
		Assert.hasText(poolName, "poolName must not be empty");
		Objects.requireNonNull(spec, "SandboxSpec must not be null");

		lock.lock();
		try {
			if (pools.containsKey(poolName)) {
				throw new SandboxException("SandboxPool already registered: " + poolName);
			}

			SandboxPool pool = sandboxPoolResolver.resolve(spec);
			pools.put(poolName, pool);
		}
		finally {
			lock.unlock();
		}
	}

	/**
	 * 卸载并销毁指定名称的 SandboxPool。
	 * @param poolName 沙箱池名称
	 */
	public void unregister(String poolName) {
		Assert.hasText(poolName, "poolName must not be empty");

		lock.lock();
		try {
			SandboxPool pool = pools.remove(poolName);
			if (pool != null) {
				pool.close();
			}
		}
		finally {
			lock.unlock();
		}
	}

	/**
	 * 获取指定名称的 SandboxPool。
	 * @param poolName 沙箱池名称
	 * @return SandboxPool
	 */
	public SandboxPool getPool(String poolName) {
		Assert.hasText(poolName, "poolName must not be empty");

		SandboxPool pool = pools.get(poolName);
		if (pool == null) {
			throw new SandboxException("SandboxPool not found: " + poolName);
		}
		return pool;
	}

	/**
	 * 返回当前已注册的所有 SandboxPool 名称。
	 */
	public Set<String> listPools() {
		return Collections.unmodifiableSet(pools.keySet());
	}

	/**
	 * 从指定 SandboxPool 中获取一个 Sandbox（可阻塞）。
	 * @param poolName 沙箱池名称
	 * @param timeout 超时时间
	 * @return Sandbox 实例
	 */
	public <T extends Sandbox> T acquire(String poolName, Duration timeout)
			throws InterruptedException, TimeoutException {
		return (T) getPool(poolName).acquire(timeout);
	}

	/**
	 * 从指定 SandboxPool 中获取一个 Sandbox（使用默认策略）。
	 * @param poolName 沙箱池名称
	 * @return Sandbox 实例
	 */
	public <T extends Sandbox> T acquire(String poolName) throws InterruptedException {
		return (T) getPool(poolName).acquire();
	}

	/**
	 * 将 Sandbox 归还至指定的 SandboxPool。
	 * @param poolName 沙箱池名称
	 * @param sandbox 沙箱实例
	 */
	public void release(String poolName, Sandbox sandbox) {
		Objects.requireNonNull(sandbox, "sandbox must not be null");
		getPool(poolName).release(sandbox);
	}

	/**
	 * 销毁指定 Sandbox，不再归还池中。
	 * @param poolName 沙箱池名称
	 * @param sandbox 沙箱实例
	 */
	public void destroy(String poolName, Sandbox sandbox) {
		Objects.requireNonNull(sandbox, "sandbox must not be null");
		getPool(poolName).destroy(sandbox);
	}

	/**
	 * 关闭 Manager，并销毁所有已注册的 SandboxPool。
	 */
	@Override
	public void close() {
		lock.lock();
		try {
			for (SandboxPool pool : pools.values()) {
				try {
					pool.close();
				}
				catch (Exception ignored) {
					// swallow
				}
			}
			pools.clear();
		}
		finally {
			lock.unlock();
		}
	}

}
