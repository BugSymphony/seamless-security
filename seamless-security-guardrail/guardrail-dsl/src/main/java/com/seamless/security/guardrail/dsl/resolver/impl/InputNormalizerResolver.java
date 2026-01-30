package com.seamless.security.guardrail.dsl.resolver.impl;

import com.seamless.security.guardrail.api.pipeline.InputNormalizer;
import com.seamless.security.guardrail.dsl.assembler.AssemblyContext;
import com.seamless.security.guardrail.dsl.resolver.AbstractResolver;
import com.seamless.security.guardrail.dsl.spec.pipeline.InputNormalizerSpec;
import com.seamless.security.guardrail.dsl.spi.InputNormalizerFactory;

/**
 * 输入数据预处理解析器
 *
 * @author William Qin
 **/
public class InputNormalizerResolver
		extends AbstractResolver<InputNormalizerSpec, InputNormalizer, InputNormalizerFactory> {

	public InputNormalizerResolver() {
		super(InputNormalizerFactory.class);
	}

	@Override
	protected String resolveKey(InputNormalizerSpec normalizerSpec) {
		return normalizerSpec.getType();
	}

	@Override
	protected InputNormalizer create(InputNormalizerFactory normalizerFactory, InputNormalizerSpec normalizerSpec,
			AssemblyContext context) {
		return normalizerFactory.create(normalizerSpec, context);
	}

}
