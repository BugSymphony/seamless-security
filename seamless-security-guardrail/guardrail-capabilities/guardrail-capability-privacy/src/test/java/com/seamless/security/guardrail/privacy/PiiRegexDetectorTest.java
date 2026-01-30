package com.seamless.security.guardrail.privacy;

import java.io.IOException;
import java.io.InputStream;

import org.junit.jupiter.api.Test;

import com.seamless.security.guardrail.api.engine.GuardrailDecision;
import com.seamless.security.guardrail.api.engine.GuardrailEngine;
import com.seamless.security.guardrail.api.model.DecisionEvidence;
import com.seamless.security.guardrail.dsl.Guardrails;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author William Qin
 **/
public class PiiRegexDetectorTest {

	private static final String TEST_YAML = "guardrail-pii.yaml";

	@Test
	public void testPiiRegexDetector() throws IOException {
		// 测试手机号检测
		GuardrailDecision phoneDecision = getEngine().evaluate("My phone number is 13812345678 and 367344");
		assertNotNull(phoneDecision);
		DecisionEvidence phoneEvidence = phoneDecision.getEvidences()
			.stream()
			.filter(e -> "pii-regex-detector".equals(e.detectorId()))
			.findFirst()
			.orElse(null);
		assertNotNull(phoneEvidence);
		assertTrue(phoneEvidence.hits().size() == 1);
		assertEquals("13812345678", phoneEvidence.hits().get(0).term());
	}

	private GuardrailEngine getEngine() throws IOException {
		InputStream is = getClass().getClassLoader().getResourceAsStream(TEST_YAML);
		return Guardrails.fromYaml(is);
	}

}
