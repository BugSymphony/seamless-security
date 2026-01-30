package com.seamless.security.sandbox.core.resolver;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.seamless.security.sandbox.core.SandboxPool;
import com.seamless.security.sandbox.core.provider.SandboxPoolProvider;

/**
 * 沙箱池解析器
 *
 * @author William Qin
 **/
public class SandboxPoolResolver extends ProviderResolver<SandboxPool, SandboxPoolProvider> {

	private static final Logger logger = LoggerFactory.getLogger(SandboxPoolResolver.class);

	public SandboxPoolResolver() {
		super(SandboxPoolProvider.class);
	}

	public SandboxPoolResolver(List<SandboxPoolProvider> providers) {
		super(providers);
	}

	@Override
	protected Logger getLogger() {
		return logger;
	}

}
