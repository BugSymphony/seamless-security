package com.seamless.security.guardrail.dsl.spi;

import com.seamless.security.guardrail.api.pipeline.DecisionTransformer;
import com.seamless.security.guardrail.dsl.spec.pipeline.DecisionTransformerSpec;

/**
 * 决策转换器工厂接口
 *
 * @author William Qin
 **/
public interface DecisionTransformerFactory extends ComponentFactory<DecisionTransformer, DecisionTransformerSpec> {

}
