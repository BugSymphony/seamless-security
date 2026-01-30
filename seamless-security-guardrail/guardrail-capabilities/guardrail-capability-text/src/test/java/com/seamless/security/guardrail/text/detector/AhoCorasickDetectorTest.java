package com.seamless.security.guardrail.text.detector;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.seamless.security.guardrail.api.detector.DetectorContext;
import com.seamless.security.guardrail.api.detector.DetectorResult;
import com.seamless.security.guardrail.api.detector.Hit;
import com.seamless.security.guardrail.api.model.Severity;
import com.seamless.security.guardrail.api.prohibited.ProhibitedEntry;
import com.seamless.security.guardrail.api.prohibited.ProhibitedLibrary;
import com.seamless.security.guardrail.api.prohibited.ProhibitedSource;
import com.seamless.security.guardrail.api.prohibited.ProhibitedType;
import com.seamless.security.guardrail.core.detector.DefaultDetectorContext;
import com.seamless.security.guardrail.core.util.CollectionUtils;
import com.seamless.security.guardrail.text.prohibited.DefaultProhibitedLibrary;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author William Qin
 **/
public class AhoCorasickDetectorTest {

	private static Object[][] ENTRIES = new Object[][] {
			{ ProhibitedType.LEXICAL, Severity.CRITICAL, "apple", List.of("fruit") },
			{ ProhibitedType.LEXICAL, Severity.HIGH, "bomb", List.of("weapon") },
			{ ProhibitedType.PHRASE, Severity.CRITICAL, "kill them all", List.of("violence") },
			{ ProhibitedType.LEXICAL, Severity.MEDIUM, "kill hello", List.of("violence") }, };

	private AhoCorasickDetector detector;

	@BeforeEach
	void setUp() {
		// 违规库
		List<ProhibitedEntry> entries = Arrays.stream(ENTRIES).map(ProhibitedEntry::of).collect(Collectors.toList());
		ProhibitedLibrary library = DefaultProhibitedLibrary.of("test-lib", ProhibitedSource.BUILTIN, entries);

		// 创建检测器
		detector = new AhoCorasickDetector("ac-detector", library, true);
	}

	@Test
	void should_detect_single_keyword() {
		DetectorContext ctx = new DefaultDetectorContext("This text contains a bomb.");

		DetectorResult result = detector.detect(ctx);

		assertEquals(result.hits().size(), 1);

		Hit hit = result.hits().get(0);
		assertEquals(hit.term(), "bomb");
		assertEquals(hit.entry().severity(), Severity.HIGH);
		assertEquals(hit.entry().type(), ProhibitedType.LEXICAL);
		assertTrue(hit.start() >= 0);
		assertTrue(hit.end() > hit.start());
	}

	@Test
	void should_detect_phrase() {
		DetectorContext ctx = new DefaultDetectorContext("We should kill them all now.");

		DetectorResult result = detector.detect(ctx);

		assertEquals(result.hits().size(), 1);

		Hit hit = result.hits().get(0);
		assertEquals(hit.term(), "kill them all");
		assertEquals(hit.entry().severity(), Severity.CRITICAL);
		assertEquals(hit.entry().type(), ProhibitedType.PHRASE);
	}

	@Test
	void shouldReturnEmpty_when_noMatch() {
		DetectorContext ctx = new DefaultDetectorContext("This is a totally safe sentence.");

		DetectorResult result = detector.detect(ctx);
		assertTrue(CollectionUtils.isEmpty(result.hits()));
	}

	@Test
	void should_detect_multiple_hits() {
		DetectorContext ctx = new DefaultDetectorContext("bomb bomb kill them all");

		DetectorResult result = detector.detect(ctx);

		assertEquals(result.hits().size(), 3);

		assertArrayEquals(result.hits().stream().map(Hit::term).toArray(),
				new String[] { "bomb", "bomb", "kill them all" });
	}

}
