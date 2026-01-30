package com.seamless.security.guardrail.dsl.spec;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import com.seamless.security.guardrail.dsl.spec.pipeline.DecisionTransformerSpec;
import com.seamless.security.guardrail.dsl.spec.pipeline.DetectorSpec;
import com.seamless.security.guardrail.dsl.spec.pipeline.InputNormalizerSpec;

/**
 * Pipeline 规范对象
 *
 * @author William Qin
 **/
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PipelineSpec {

	private List<InputNormalizerSpec> normalizers = List.of();

	private List<DetectorSpec> detectors = List.of();

	private List<DecisionTransformerSpec> transformers = List.of();

}
