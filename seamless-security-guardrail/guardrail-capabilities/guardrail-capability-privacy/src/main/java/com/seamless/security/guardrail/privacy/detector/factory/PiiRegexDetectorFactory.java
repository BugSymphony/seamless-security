package com.seamless.security.guardrail.privacy.detector.factory;

import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import org.kohsuke.MetaInfServices;

import com.seamless.security.guardrail.api.detector.Detector;
import com.seamless.security.guardrail.core.util.Assert;
import com.seamless.security.guardrail.dsl.assembler.AssemblyContext;
import com.seamless.security.guardrail.dsl.exception.ResolverException;
import com.seamless.security.guardrail.dsl.spec.pipeline.DetectorSpec;
import com.seamless.security.guardrail.dsl.spi.DetectorFactory;
import com.seamless.security.guardrail.privacy.detector.PiiRegexDetector;

/**
 * @author William Qin
 **/
@MetaInfServices(DetectorFactory.class)
public class PiiRegexDetectorFactory implements DetectorFactory {

	@Override
	public String key() {
		return "pii-regex";
	}

	@Override
	public Detector create(DetectorSpec spec, AssemblyContext context) {
		List<String> enabledTypes = spec.require("enabledTypes", new TypeReference<>() {
		});
		Assert.notEmpty(enabledTypes, "enabledTypes must not be empty");

		boolean ignoreCase = spec.optional("ignoreCase", Boolean.class, false);
		int chunkSize = spec.optional("chunkSize", Integer.class, 8_192);
		int overlapSize = spec.optional("overlapSize", Integer.class, 32);
		Assert.state(chunkSize > 0, "chunkSize must be greater than 0");
		Assert.state(overlapSize > 0, "overlapSize must be greater than 0");

		try {
			return new PiiRegexDetector(spec.getName(), ignoreCase, chunkSize, overlapSize, enabledTypes);
		}
		catch (Exception e) {
			throw new ResolverException("Failed to create " + key() + " detector", e);
		}
	}

}
