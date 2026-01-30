package com.seamless.security.guardrail.text.detector;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.seamless.security.guardrail.api.detector.DetectorContext;
import com.seamless.security.guardrail.api.detector.Hit;
import com.seamless.security.guardrail.api.prohibited.ProhibitedEntry;
import com.seamless.security.guardrail.api.prohibited.ProhibitedLibrary;
import com.seamless.security.guardrail.api.prohibited.ProhibitedSource;
import com.seamless.security.guardrail.core.detector.DefaultDetectorContext;
import com.seamless.security.guardrail.text.prohibited.DefaultProhibitedLibrary;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author William Qin
 **/
class RegexDetectorTest {

	@Test
	void should_detect_simple_regex() {
		ProhibitedLibrary library = DefaultProhibitedLibrary.of("test-lib", ProhibitedSource.BUILTIN,
				List.of(ProhibitedEntry.of("bad")));

		RegexDetector detector = new RegexDetector("regex", library, false);

		DetectorContext ctx = new DefaultDetectorContext("this is bad text");

		List<Hit> hits = detector.detect(ctx).hits();

		assertEquals(1, hits.size());
		assertEquals("bad", hits.get(0).term());
		assertEquals(8, hits.get(0).location().start());
		assertEquals(11, hits.get(0).location().end());
	}

	@Test
	void should_ignore_case_when_enabled() {
		ProhibitedLibrary library = DefaultProhibitedLibrary.of("test-lib", ProhibitedSource.BUILTIN,
				List.of(ProhibitedEntry.of("bad")));

		RegexDetector detector = new RegexDetector("regex", library, true);

		DetectorContext ctx = new DefaultDetectorContext("BAD");

		List<Hit> hits = detector.detect(ctx).hits();

		assertEquals(1, hits.size());
	}

	@Test
	void should_detect_multiple_hits() {
		ProhibitedLibrary library = DefaultProhibitedLibrary.of("test-lib", ProhibitedSource.BUILTIN,
				List.of(ProhibitedEntry.of("bad")));

		RegexDetector detector = new RegexDetector("regex", library, false);

		DetectorContext ctx = new DefaultDetectorContext("bad and bad again");

		List<Hit> hits = detector.detect(ctx).hits();

		assertEquals(2, hits.size());
	}

	@Test
	void should_handle_empty_text() {
		ProhibitedLibrary library = DefaultProhibitedLibrary.of("test-lib", ProhibitedSource.BUILTIN,
				List.of(ProhibitedEntry.of("bad")));

		RegexDetector detector = new RegexDetector("regex", library, false);

		DetectorContext ctx = new DefaultDetectorContext("");
		System.out.println(detector.detect(ctx));
		// assertTrue(detector.detect(ctx));
	}

	@Test
	void should_detect_across_chunk_boundary() {
		ProhibitedLibrary library = DefaultProhibitedLibrary.of("test-lib", ProhibitedSource.BUILTIN,
				List.of(ProhibitedEntry.of("12345")));

		int chunkSize = 16;

		RegexDetector detector = new RegexDetector("regex", library, false, chunkSize, 32);

		String text = "aaaaabbbibuub12345ccccc"; // 命中跨 chunk
		DetectorContext ctx = new DefaultDetectorContext(text);

		List<Hit> hits = detector.detect(ctx).hits();

		assertEquals(1, hits.size());
		assertEquals("12345", hits.get(0).term());
	}

}