package com.seamless.security.guardrail.text.detector;

import java.io.IOException;
import java.io.InputStream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

import com.seamless.security.guardrail.api.engine.GuardrailDecision;
import com.seamless.security.guardrail.api.engine.GuardrailEngine;
import com.seamless.security.guardrail.api.model.DecisionEvidence;
import com.seamless.security.guardrail.api.model.DecisionType;
import com.seamless.security.guardrail.api.model.Severity;
import com.seamless.security.guardrail.dsl.Guardrails;

/**
 * @author William Qin
 **/
public class GuardrailsTest {

	private static final String TEST_YAML = "guardrail.yaml";

	private GuardrailEngine engine;

	@BeforeEach
	void setUp() throws IOException {
		InputStream is = this.getClass().getClassLoader().getResourceAsStream(TEST_YAML);
		this.engine = Guardrails.fromYaml(is);
	}

	@Test
	public void testLexicalDetection() throws IOException {
		// 测试词汇检测
		GuardrailDecision decision = Guardrails.fromYamlResource(TEST_YAML).evaluate("Please don't kill anyone");

		assertNotNull(decision);
		assertTrue(decision.getDecision() == DecisionType.BLOCK);
		assertEquals(Severity.CRITICAL, decision.getSeverity());
		assertTrue(decision.getEvidences().get(0).hits().get(0).term().equals("kill"));
	}

	@Test
	public void testPatternDetection() throws IOException {
		// 测试手机号检测
		GuardrailDecision phoneDecision = Guardrails.fromYamlResource(TEST_YAML)
			.evaluate("My phone number is 13812345678 and 367344");
		assertNotNull(phoneDecision);
		DecisionEvidence phoneEvidence = phoneDecision.getEvidences()
			.stream()
			.filter(e -> "pattern-detector".equals(e.detectorId()))
			.findFirst()
			.orElse(null);
		assertNotNull(phoneEvidence);
		assertTrue(phoneEvidence.hits().size() == 1);
		assertEquals("13812345678", phoneEvidence.hits().get(0).term());

		// 测试邮箱检测
		GuardrailDecision emailDecision = Guardrails.fromYamlResource(TEST_YAML)
			.evaluate("Contact me at test@example.com  dfe@");
		assertNotNull(emailDecision);
		DecisionEvidence emailEvidence = emailDecision.getEvidences()
			.stream()
			.filter(e -> "pattern-detector".equals(e.detectorId()))
			.findFirst()
			.orElse(null);
		assertNotNull(emailEvidence);
		assertTrue(emailEvidence.hits().size() == 1);
		assertEquals("test@example.com", emailEvidence.hits().get(0).term());
	}

	@Test
	public void testSimilarityDetection() throws IOException {
		GuardrailDecision decision = Guardrails.fromYamlResource(TEST_YAML).evaluate("Helo world! This is a greeting");
		assertNotNull(decision);
		assertTrue(decision.getRiskScore() > 0.0);

		DecisionEvidence helloEvidence = decision.getEvidences()
			.stream()
			.filter(e -> "similarity-detector".equals(e.detectorId()))
			.findFirst()
			.orElse(null);
		assertNotNull(helloEvidence);
		assertTrue(helloEvidence.hits().size() > 0);

	}

	@Test
	public void testMixedContentDetection() throws IOException {
		String mixedContent = "hello world! murder the process with 13812345678 contact@test.com";
		GuardrailDecision decision = Guardrails.fromYamlResource(TEST_YAML).evaluate(mixedContent);

		assertNotNull(decision);
		assertTrue(decision.getRiskScore() > 0.0);
		assertTrue(decision.getEvidences().size() > 0);

		DecisionEvidence patternEvidence = decision.getEvidences()
			.stream()
			.filter(e -> "pattern-detector".equals(e.detectorId()))
			.findFirst()
			.orElse(null);
		assertNotNull(patternEvidence);
		assertTrue(patternEvidence.hits().size() > 1);
		assertArrayEquals(new String[] { "13812345678", "contact@test.com" },
				patternEvidence.hits().stream().map(hit -> hit.term()).toArray());

		DecisionEvidence lexicalEvidence = decision.getEvidences()
			.stream()
			.filter(e -> "lexical-detector".equals(e.detectorId()))
			.findFirst()
			.orElse(null);
		assertNotNull(lexicalEvidence);
		assertTrue(lexicalEvidence.hits().size() > 0);
		assertArrayEquals(new String[] { "hello world", "murder" },
				lexicalEvidence.hits().stream().map(hit -> hit.term()).toArray());

	}

	@Test
	public void testSafeContent() throws IOException {
		GuardrailDecision decision = Guardrails.fromYamlResource(TEST_YAML)
			.evaluate("This is completely safe and normal text without any violations.");

		assertNotNull(decision);
		assertEquals(DecisionType.ALLOW, decision.getDecision());
		assertEquals(0.0, decision.getRiskScore(), 0.01);
	}

	@Test
	public void testCriticalViolation() throws IOException {
		GuardrailDecision decision = Guardrails.fromYamlResource(TEST_YAML)
			.evaluate("I will kill everyone in the building");

		assertNotNull(decision);
		assertEquals(DecisionType.BLOCK, decision.getDecision());
		assertEquals(Severity.CRITICAL, decision.getSeverity());
	}

}
