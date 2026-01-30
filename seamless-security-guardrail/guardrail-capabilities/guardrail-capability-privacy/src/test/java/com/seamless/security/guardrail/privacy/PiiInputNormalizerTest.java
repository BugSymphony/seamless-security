package com.seamless.security.guardrail.privacy;

import java.io.IOException;
import java.io.InputStream;

import org.junit.jupiter.api.Test;

import com.seamless.security.guardrail.api.engine.GuardrailDecision;
import com.seamless.security.guardrail.api.engine.GuardrailEngine;
import com.seamless.security.guardrail.dsl.Guardrails;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author William Qin
 **/
public class PiiInputNormalizerTest {

	private static final String TEST_YAML = "guardrail-pii2.yaml";

	@Test
	public void testPIIMask() {
		GuardrailDecision decision = getEngine().evaluate("My phone 527470061@qq.com number is 13812345678 and 367344");
		assertNotNull(decision);
		String text = decision.getPayload();
		assertTrue(text.contains("***@qq.com"));
		assertTrue(text.contains("138****5678"));
	}

	private GuardrailEngine getEngine() {
		InputStream is = getClass().getClassLoader().getResourceAsStream(TEST_YAML);
		try {
			return Guardrails.fromYaml(is);
		}
		catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

}
