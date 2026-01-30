package com.seamless.security.sandbox.local;

import org.kohsuke.MetaInfServices;

import com.seamless.security.sandbox.core.SandboxType;
import com.seamless.security.sandbox.core.provider.SandboxProvider;

/**
 * 本地沙箱提供者
 *
 * @author William Qin
 **/
@MetaInfServices(SandboxProvider.class)
public class LocalSandboxProvider implements SandboxProvider<LocalSandbox, LocalSandboxSpec> {

	@Override
	public SandboxType type() {
		return SandboxType.LOCAL;
	}

	@Override
	public LocalSandbox create(LocalSandboxSpec spec) throws Exception {
		return new LocalSandbox(spec);
	}

}
