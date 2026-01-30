package com.seamless.security.guardrail.dsl.resolver.impl;

import com.seamless.security.guardrail.api.pipeline.DecisionTransformer;
import com.seamless.security.guardrail.dsl.assembler.AssemblyContext;
import com.seamless.security.guardrail.dsl.resolver.AbstractResolver;
import com.seamless.security.guardrail.dsl.spec.pipeline.DecisionTransformerSpec;
import com.seamless.security.guardrail.dsl.spi.DecisionTransformerFactory;

/**
 * 决策转换器解析器
 *
 * @author William Qin
 **/
public class DecisionTransformerResolver
		extends AbstractResolver<DecisionTransformerSpec, DecisionTransformer, DecisionTransformerFactory> {

	public DecisionTransformerResolver() {
		super(DecisionTransformerFactory.class);
	}

	@Override
	protected String resolveKey(DecisionTransformerSpec spec) {
		return spec.getType();
	}

	@Override
	protected DecisionTransformer create(DecisionTransformerFactory decisionTransformerFactory,
			DecisionTransformerSpec decisionTransformerSpec, AssemblyContext context) {
		return decisionTransformerFactory.create(decisionTransformerSpec, context);
	}

}
