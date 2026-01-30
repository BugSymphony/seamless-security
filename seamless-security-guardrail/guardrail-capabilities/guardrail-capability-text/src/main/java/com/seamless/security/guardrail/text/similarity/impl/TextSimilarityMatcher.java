package com.seamless.security.guardrail.text.similarity.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import org.simmetrics.StringMetric;
import org.simmetrics.metrics.StringMetrics;

import com.seamless.security.guardrail.api.prohibited.ProhibitedEntry;
import com.seamless.security.guardrail.api.prohibited.ProhibitedLibrary;
import com.seamless.security.guardrail.core.util.Assert;
import com.seamless.security.guardrail.core.util.StringUtils;
import com.seamless.security.guardrail.text.similarity.SimilarityMatch;
import com.seamless.security.guardrail.text.similarity.SimilarityMatcher;

/**
 * 文本相似度匹配
 * <p>
 * 基于 SimMetrics 提供的文本相似度算法
 * </p>
 *
 * @author William Qin
 **/
public class TextSimilarityMatcher implements SimilarityMatcher {

	/**
	 * 文本相似度算法
	 */
	private final StringMetric metric;

	/**
	 * 违规库
	 */
	private final ProhibitedLibrary library;

	/**
	 * 允许的最大长度差（segment vs 违规词） 用于粗筛，避免无意义的相似度计算
	 */
	private int maxLengthDelta = 3;

	/**
	 * 相似度阈值 达到或超过该阈值的匹配才会被视为命中
	 */
	private double similarityThreshold = 0.55;

	public TextSimilarityMatcher(ProhibitedLibrary library) {
		this.library = Objects.requireNonNull(library, "library cannot be null");
		Assert.state(library.size() > 0, "library cannot be empty");

		this.metric = StringMetrics.jaroWinkler();
	}

	@Override
	public List<SimilarityMatch> match(String segment) {

		// 忽略空片段
		if (!StringUtils.hasText(segment)) {
			return Collections.emptyList();
		}

		List<SimilarityMatch> matches = new ArrayList<>();

		// TODO 遍历匹配计算未来优化
		for (ProhibitedEntry entry : library.entries()) {

			String word = entry.content();

			// 粗筛：若文本片段与违规词长度差超过阈值，则不进行相似度计算
			if (Math.abs(segment.length() - word.length()) > maxLengthDelta) {
				continue;
			}

			// 相似度计算
			double similarity = metric.compare(segment, word);

			// 命中判断
			if (similarity >= similarityThreshold) {
				matches.add(new SimilarityMatch(segment, entry, similarity));
			}
		}

		return matches;
	}

}
