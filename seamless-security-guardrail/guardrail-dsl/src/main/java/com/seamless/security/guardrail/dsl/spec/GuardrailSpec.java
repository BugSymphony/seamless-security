package com.seamless.security.guardrail.dsl.spec;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Guardrail Spec 规范对象
 *
 * @author William Qin
 **/
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GuardrailSpec {

	private String name = "default";

	private String version = "1.0.0";

	private EngineSpec engine = new EngineSpec();

	private List<ProhibitedLibrarySpec> resources;

	private PipelineSpec pipeline;

}
