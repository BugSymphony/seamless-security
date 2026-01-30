package com.seamless.security.sandbox.core.resolver;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.seamless.security.sandbox.core.Sandbox;
import com.seamless.security.sandbox.core.provider.SandboxProvider;

/**
 * 沙箱解析器
 *
 * @author William Qin
 **/
public class SandboxResolver extends ProviderResolver<Sandbox, SandboxProvider> {

	private static final Logger logger = LoggerFactory.getLogger(SandboxResolver.class);

	public SandboxResolver() {
		super(SandboxProvider.class);
	}

	public SandboxResolver(Class<SandboxProvider> spiType) {
		super(spiType);
	}

	@Override
	protected Logger getLogger() {
		return logger;
	}

}
