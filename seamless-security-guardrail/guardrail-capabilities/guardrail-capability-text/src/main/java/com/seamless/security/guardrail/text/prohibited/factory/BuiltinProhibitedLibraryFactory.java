package com.seamless.security.guardrail.text.prohibited.factory;

import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import org.kohsuke.MetaInfServices;

import com.seamless.security.guardrail.api.prohibited.ProhibitedEntry;
import com.seamless.security.guardrail.api.prohibited.ProhibitedLibrary;
import com.seamless.security.guardrail.api.prohibited.ProhibitedSource;
import com.seamless.security.guardrail.dsl.assembler.AssemblyContext;
import com.seamless.security.guardrail.dsl.exception.ResolverException;
import com.seamless.security.guardrail.dsl.spec.ProhibitedLibrarySpec;
import com.seamless.security.guardrail.dsl.spi.ProhibitedLibraryFactory;
import com.seamless.security.guardrail.text.prohibited.DefaultProhibitedLibrary;

/**
 * 内置违规库工厂
 *
 * @author William Qin
 **/
@MetaInfServices(ProhibitedLibraryFactory.class)
public class BuiltinProhibitedLibraryFactory implements ProhibitedLibraryFactory {

	@Override
	public String key() {
		return ProhibitedSource.BUILTIN.name();
	}

	@Override
	public ProhibitedLibrary create(ProhibitedLibrarySpec spec, AssemblyContext context) {
		List<ProhibitedEntry> entries = spec.require("entries", new TypeReference<>() {
		});
		try {
			return DefaultProhibitedLibrary.of(spec.getName(), ProhibitedSource.BUILTIN, entries);
		}
		catch (Exception e) {
			throw new ResolverException("Failed to create " + key() + " detector", e);
		}
	}

}
