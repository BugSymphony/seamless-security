package com.seamless.security.sandbox.spring.proxy.supplier;

import com.seamless.security.sandbox.core.Sandbox;
import com.seamless.security.sandbox.core.SandboxPoolManager;

/**
 * 池化 Sandbox Supplier
 *
 * @author William Qin
 **/

public class PooledSandboxSupplier implements SandboxSupplier {

	private final SandboxPoolManager poolManager;

	private final String poolName;

	public PooledSandboxSupplier(SandboxPoolManager poolManager, String poolName) {
		this.poolManager = poolManager;
		this.poolName = poolName;
	}

	@Override
	public Sandbox acquire() {
		try {
			return poolManager.acquire(poolName);
		}
		catch (InterruptedException e) {
			throw new RuntimeException(e);
		}
	}

	@Override
	public void release(Sandbox sandbox) {
		poolManager.release(poolName, sandbox);
	}

}