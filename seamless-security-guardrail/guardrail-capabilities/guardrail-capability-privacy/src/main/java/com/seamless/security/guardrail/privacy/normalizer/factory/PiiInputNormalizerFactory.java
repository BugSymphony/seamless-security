package com.seamless.security.guardrail.privacy.normalizer.factory;

import org.kohsuke.MetaInfServices;

import com.seamless.security.guardrail.api.pipeline.InputNormalizer;
import com.seamless.security.guardrail.dsl.assembler.AssemblyContext;
import com.seamless.security.guardrail.dsl.spec.pipeline.DetectorSpec;
import com.seamless.security.guardrail.dsl.spec.pipeline.InputNormalizerSpec;
import com.seamless.security.guardrail.dsl.spi.InputNormalizerFactory;
import com.seamless.security.guardrail.privacy.detector.PiiRegexDetector;
import com.seamless.security.guardrail.privacy.detector.factory.PiiRegexDetectorFactory;
import com.seamless.security.guardrail.privacy.pii.masking.PiiMasker;
import com.seamless.security.guardrail.privacy.normalizer.PiiInputNormalizer;

/**
 * PII输入数据预处理工厂
 *
 * @author William Qin
 **/
@MetaInfServices(InputNormalizerFactory.class)
public class PiiInputNormalizerFactory implements InputNormalizerFactory {

	private final PiiRegexDetectorFactory detectorFactory = new PiiRegexDetectorFactory();

	@Override
	public String key() {
		return "pii";
	}

	@Override
	public InputNormalizer create(InputNormalizerSpec spec, AssemblyContext context) {
		DetectorSpec detectorSpec = spec.require("detector", DetectorSpec.class);
		PiiRegexDetector piiRegexDetector = (PiiRegexDetector) detectorFactory.create(detectorSpec, context);
		PiiMasker piiMasker = new PiiMasker();
		return new PiiInputNormalizer(piiRegexDetector, piiMasker);
	}

}
