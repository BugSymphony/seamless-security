package com.seamless.security.guardrail.dsl.resolver.impl;

import com.seamless.security.guardrail.api.detector.Detector;
import com.seamless.security.guardrail.dsl.assembler.AssemblyContext;
import com.seamless.security.guardrail.dsl.resolver.AbstractResolver;
import com.seamless.security.guardrail.dsl.spec.pipeline.DetectorSpec;
import com.seamless.security.guardrail.dsl.spi.DetectorFactory;

/**
 * 检测器解析器
 *
 * @author William Qin
 **/
public class DetectorResolver extends AbstractResolver<DetectorSpec, Detector, DetectorFactory> {

	public DetectorResolver() {
		super(DetectorFactory.class);
	}

	@Override
	protected String resolveKey(DetectorSpec spec) {
		return spec.getType();
	}

	@Override
	protected Detector create(DetectorFactory detectorFactory, DetectorSpec detectorSpec, AssemblyContext context) {
		return detectorFactory.create(detectorSpec, context);
	}

}
