package com.seamless.security.guardrail.text.detector.factory;

import org.kohsuke.MetaInfServices;

import com.seamless.security.guardrail.api.detector.Detector;
import com.seamless.security.guardrail.api.prohibited.ProhibitedLibrary;
import com.seamless.security.guardrail.core.util.Assert;
import com.seamless.security.guardrail.dsl.assembler.AssemblyContext;
import com.seamless.security.guardrail.dsl.exception.ResolverException;
import com.seamless.security.guardrail.dsl.spec.pipeline.DetectorSpec;
import com.seamless.security.guardrail.dsl.spi.DetectorFactory;
import com.seamless.security.guardrail.text.detector.RegexDetector;

/**
 * 正则表达式检测器工厂
 *
 * @author William Qin
 **/
@MetaInfServices(DetectorFactory.class)
public class RegexDetectorFactory implements DetectorFactory {

	@Override
	public String key() {
		return "regex";
	}

	@Override
	public Detector create(DetectorSpec spec, AssemblyContext context) {
		ProhibitedLibrary library = context.getLibrary(spec.getLibrary());
		Assert.state(library != null && library.size() > 0, "Library is empty: " + spec.getLibrary());

		boolean ignoreCase = spec.optional("ignoreCase", Boolean.class, false);
		int chunkSize = spec.optional("chunkSize", Integer.class, 8_192);
		int overlapSize = spec.optional("overlapSize", Integer.class, 32);
		Assert.state(chunkSize > 0, "chunkSize must be greater than 0");
		Assert.state(overlapSize > 0, "overlapSize must be greater than 0");

		try {
			return new RegexDetector(spec.getName(), library, ignoreCase, chunkSize, overlapSize);
		}
		catch (Exception e) {
			throw new ResolverException("Failed to create " + key() + " detector", e);
		}
	}

}
