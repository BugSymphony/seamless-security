package com.seamless.security.sandbox.docker.pool;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicBoolean;

import lombok.Getter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.seamless.security.sandbox.docker.instance.ContainerInstance;

/**
 * Docker 容器池实例
 *
 * @author William Qin
 **/
@Getter
public class PooledInstance {

	private static final Logger logger = LoggerFactory.getLogger(PooledInstance.class);

	private final ContainerInstance delegate;

	private final String id;

	private final Instant createdAt;

	private volatile Instant lastUsed;

	private volatile boolean borrowed;

	private final AtomicBoolean destroyed = new AtomicBoolean(false);

	public PooledInstance(ContainerInstance delegate) {
		this.delegate = delegate;
		this.id = delegate.getId();
		this.createdAt = Instant.now();
		this.lastUsed = Instant.now();
		this.borrowed = false;
	}

	public void markBorrowed() {
		borrowed = true;
		lastUsed = Instant.now();
	}

	public void markReturned() {
		borrowed = false;
		lastUsed = Instant.now();
	}

	public boolean isDestroyed() {
		return destroyed.get();
	}

	/**
	 * 销毁容器实例
	 */
	public void destroy() {
		if (destroyed.compareAndSet(false, true)) {
			try {
				delegate.stop();
			}
			catch (Exception ignored) {
				logger.error("Failed to stop container id={}", id);
			}
		}
	}

	/**
	 * 简单健康检查
	 * @param cmd 健康检查命令
	 */
	public boolean simpleHealthCheck(String[] cmd) {
		if (isDestroyed() || !delegate.isRunning())
			return false;
		try {
			if (cmd == null || cmd.length == 0) {
				return true;
			}
			final String[] execCmd = cmd;
			var result = delegate.execute(execCmd);
			return result.exitCode() == 0;
		}
		catch (Exception e) {
			return false;
		}
	}

}
