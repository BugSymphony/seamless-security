package com.seamless.security.guardrail.dsl;

import java.io.IOException;

import org.junit.jupiter.api.Test;

import com.seamless.security.guardrail.api.engine.GuardrailEngine;

/**
 * @author William Qin
 **/
public class GuardrailsTest {

	private static final String VALID_YAML_CONTENT = """
			name: "test-guardrail"
			version: "1.0.0"
			engine:
			  execution:
			    parallel: false
			    timeout: 3000
			pipeline:
			  detectors: []
			resources: []
			""";

	@Test
	public void testFromYaml() throws IOException {
		GuardrailEngine guardrailEngine = Guardrails.fromYamlContent(VALID_YAML_CONTENT);

	}

}
