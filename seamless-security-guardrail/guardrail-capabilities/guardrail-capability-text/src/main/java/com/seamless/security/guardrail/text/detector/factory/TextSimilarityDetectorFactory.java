package com.seamless.security.guardrail.text.detector.factory;

import org.kohsuke.MetaInfServices;

import com.seamless.security.guardrail.api.detector.Detector;
import com.seamless.security.guardrail.api.prohibited.ProhibitedLibrary;
import com.seamless.security.guardrail.core.util.Assert;
import com.seamless.security.guardrail.dsl.assembler.AssemblyContext;
import com.seamless.security.guardrail.dsl.exception.ResolverException;
import com.seamless.security.guardrail.dsl.spec.pipeline.DetectorSpec;
import com.seamless.security.guardrail.dsl.spi.DetectorFactory;
import com.seamless.security.guardrail.text.detector.StandardSimilarityDetector;
import com.seamless.security.guardrail.text.similarity.SimilarityMatcher;
import com.seamless.security.guardrail.text.similarity.impl.TextSimilarityMatcher;

/**
 * 文本相似度检测工厂
 * <p>
 * 基于 SimMetrics 库提供的文本相似度算法
 * </p>
 *
 * @author William Qin
 **/
@MetaInfServices(DetectorFactory.class)
public class TextSimilarityDetectorFactory implements DetectorFactory {

	@Override
	public String key() {
		return "text-similarity";
	}

	@Override
	public Detector create(DetectorSpec spec, AssemblyContext context) {

		ProhibitedLibrary library = context.getLibrary(spec.getLibrary());
		Assert.state(library != null && library.size() > 0, "Library is empty: " + spec.getLibrary());

		boolean ignoreCase = spec.optional("ignoreCase", Boolean.class, false);
		int maxWindowSize = spec.optional("maxWindowSize", Integer.class, 3);
		int minSegmentLength = spec.optional("minSegmentLength", Integer.class, 3);
		double threshold = spec.optional("threshold", Double.class, 0.5);

		// 验证参数有效性
		Assert.state(maxWindowSize > 0, "maxWindowSize must be greater than 0");
		Assert.state(minSegmentLength > 0, "minSegmentLength must be greater than 0");

		try {
			SimilarityMatcher similarityMatcher = new TextSimilarityMatcher(library);
			return new StandardSimilarityDetector(spec.getName(), library, ignoreCase, similarityMatcher, maxWindowSize,
					minSegmentLength, threshold);
		}
		catch (Exception e) {
			throw new ResolverException("Failed to create " + key() + " detector", e);
		}
	}

}
