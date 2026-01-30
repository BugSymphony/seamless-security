package com.seamless.security.guardrail.dsl.spi;

import com.seamless.security.guardrail.api.pipeline.InputNormalizer;
import com.seamless.security.guardrail.dsl.spec.pipeline.InputNormalizerSpec;

/**
 * 输入数据预处理工厂接口
 *
 * @author William Qin
 **/
public interface InputNormalizerFactory extends ComponentFactory<InputNormalizer, InputNormalizerSpec> {

}
