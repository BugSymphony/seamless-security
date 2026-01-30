package com.seamless.security.sandbox.spring.proxy.supplier;

import java.util.Objects;

import com.seamless.security.sandbox.core.Sandbox;
import com.seamless.security.sandbox.core.resolver.SandboxResolver;
import com.seamless.security.sandbox.core.spec.SandboxSpec;

/**
 * 独占 Sandbox Supplier
 *
 * @author William Qin
 **/
public class StandloneSandboxSupplier implements SandboxSupplier {

	private final SandboxResolver resolver;

	private final SandboxSpec spec;

	public StandloneSandboxSupplier(SandboxResolver resolver, SandboxSpec spec) {
		this.resolver = Objects.requireNonNull(resolver, "SandboxResolver cannot be null");
		this.spec = Objects.requireNonNull(spec, "SandboxSpec cannot be null");
	}

	@Override
	public Sandbox acquire() {
		return resolver.resolve(spec);
	}

	@Override
	public void release(Sandbox sandbox) {
		try {
			sandbox.close();
		}
		catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

}