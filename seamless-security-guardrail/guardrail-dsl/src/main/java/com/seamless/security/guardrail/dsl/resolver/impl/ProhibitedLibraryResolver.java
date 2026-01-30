package com.seamless.security.guardrail.dsl.resolver.impl;

import com.seamless.security.guardrail.api.prohibited.ProhibitedLibrary;
import com.seamless.security.guardrail.core.util.Assert;
import com.seamless.security.guardrail.dsl.assembler.AssemblyContext;
import com.seamless.security.guardrail.dsl.resolver.AbstractResolver;
import com.seamless.security.guardrail.dsl.spec.ProhibitedLibrarySpec;
import com.seamless.security.guardrail.dsl.spi.ProhibitedLibraryFactory;

/**
 * 违规库解析器
 *
 * @author William Qin
 **/
public class ProhibitedLibraryResolver
		extends AbstractResolver<ProhibitedLibrarySpec, ProhibitedLibrary, ProhibitedLibraryFactory> {

	public ProhibitedLibraryResolver() {
		super(ProhibitedLibraryFactory.class);
	}

	@Override
	protected String resolveKey(ProhibitedLibrarySpec prohibitedLibrarySpec) {
		Assert.notNull(prohibitedLibrarySpec.getSource(), "source must not be null");
		return prohibitedLibrarySpec.getSource().name();
	}

	@Override
	protected ProhibitedLibrary create(ProhibitedLibraryFactory prohibitedLibraryFactory,
			ProhibitedLibrarySpec prohibitedLibrarySpec, AssemblyContext context) {
		return prohibitedLibraryFactory.create(prohibitedLibrarySpec, context);
	}

}
