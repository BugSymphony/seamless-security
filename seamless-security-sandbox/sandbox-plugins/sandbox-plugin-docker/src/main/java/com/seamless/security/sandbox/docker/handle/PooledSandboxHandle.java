package com.seamless.security.sandbox.docker.handle;

import java.util.Objects;

import com.seamless.security.sandbox.core.SandboxHandle;
import com.seamless.security.sandbox.docker.instance.ContainerInstance;
import com.seamless.security.sandbox.docker.pool.DockerSandboxPool;

/**
 * Pool 模式下的 SandboxHandle。
 *
 * <p>
 * 容器实例由 {@link DockerSandboxPool} 统一管理：
 * <ul>
 * <li>正常结束 -> 归还到池中</li>
 * <li>异常结束 -> 销毁实例</li>
 * </ul>
 * </p>
 *
 * @author William Qin
 */
public class PooledSandboxHandle implements SandboxHandle {

	private final DockerSandboxPool pool;

	private final ContainerInstance instance;

	public PooledSandboxHandle(DockerSandboxPool pool, ContainerInstance instance) {
		this.pool = Objects.requireNonNull(pool, "pool must not be null");
		this.instance = Objects.requireNonNull(instance, "instance must not be null");
	}

	@Override
	public void onStart() {
		// no-op
	}

	/**
	 * 正常执行完成后归还实例。
	 */
	@Override
	public void onStop() {
		pool.releaseInternal(instance.getId());
	}

	/**
	 * 执行过程中发生异常。
	 *
	 * <p>
	 * Pool 模式下，异常实例必须直接销毁， 而不是归还到池中。
	 */
	@Override
	public void onError(Throwable cause) {
		pool.destroyInternal(instance.getId());
	}

}