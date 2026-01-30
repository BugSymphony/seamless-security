package com.seamless.security.sandbox.docker.handle;

import java.util.Objects;

import com.seamless.security.sandbox.core.SandboxHandle;
import com.seamless.security.sandbox.docker.instance.ContainerInstance;

/**
 * Standalone 模式下的 SandboxHandle。
 *
 * <p>
 * 每次执行独占一个容器实例：
 * <ul>
 * <li>正常结束 -> 停止容器</li>
 * <li>异常结束 -> 停止容器</li>
 * </ul>
 * </p>
 *
 * @author William Qin
 **/
public final class StandaloneSandboxHandle implements SandboxHandle {

	private final ContainerInstance container;

	public StandaloneSandboxHandle(ContainerInstance container) {
		this.container = Objects.requireNonNull(container, "container must not be null");
	}

	/**
	 * 执行结束时停止容器。
	 *
	 * <p>
	 * Standalone 模式下，容器不复用，stop 即可完成资源回收。
	 */
	@Override
	public void onStop() {
		if (!container.isRunning()) {
			return;
		}

		try {
			container.stop();
		}
		catch (Exception ignored) {
			// swallow
		}
	}

	/**
	 * 执行发生异常时的回调。
	 *
	 * <p>
	 * Standalone 模式下，异常与正常结束的处理策略一致： 直接停止并回收容器。
	 */
	@Override
	public void onError(Throwable cause) {
		onStop();
	}

}