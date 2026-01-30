package com.seamless.security.sandbox.spring.proxy.supplier;

import com.seamless.security.sandbox.core.Sandbox;

/**
 * SandboxSupplier
 *
 * @author William Qin
 **/

public interface SandboxSupplier {

	Sandbox acquire();

	void release(Sandbox sandbox);

}