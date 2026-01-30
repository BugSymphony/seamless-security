package com.seamless.security.guardrail.text.detector.factory;

import org.kohsuke.MetaInfServices;

import com.seamless.security.guardrail.api.detector.Detector;
import com.seamless.security.guardrail.api.prohibited.ProhibitedLibrary;
import com.seamless.security.guardrail.core.util.Assert;
import com.seamless.security.guardrail.dsl.assembler.AssemblyContext;
import com.seamless.security.guardrail.dsl.exception.ResolverException;
import com.seamless.security.guardrail.dsl.spec.pipeline.DetectorSpec;
import com.seamless.security.guardrail.dsl.spi.DetectorFactory;
import com.seamless.security.guardrail.text.detector.AhoCorasickDetector;

/**
 * AhoCorasickDetector 工厂
 *
 * @author William Qin
 **/
@MetaInfServices(DetectorFactory.class)
public class AhoCorasickDetectorFactory implements DetectorFactory {

	@Override
	public String key() {
		return "aho-corasick";
	}

	@Override
	public Detector create(DetectorSpec spec, AssemblyContext context) {
		ProhibitedLibrary library = context.getLibrary(spec.getLibrary());
		Assert.state(library != null && library.size() > 0, "Library is empty: " + spec.getLibrary());

		boolean ignoreCase = spec.optional("ignoreCase", Boolean.class, false);

		try {
			return new AhoCorasickDetector(spec.getName(), library, ignoreCase);
		}
		catch (Exception e) {
			throw new ResolverException("Failed to create " + key() + " detector", e);
		}
	}

}
