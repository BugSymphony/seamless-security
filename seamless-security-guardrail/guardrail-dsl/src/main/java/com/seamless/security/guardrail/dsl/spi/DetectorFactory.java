package com.seamless.security.guardrail.dsl.spi;

import com.seamless.security.guardrail.api.detector.Detector;
import com.seamless.security.guardrail.dsl.spec.pipeline.DetectorSpec;

/**
 * 检测器工厂接口
 *
 * @author William Qin
 **/
public interface DetectorFactory extends ComponentFactory<Detector, DetectorSpec> {

}
