package com.seamless.security.guardrail.text.detector;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import com.huaban.analysis.jieba.JiebaSegmenter;
import com.huaban.analysis.jieba.SegToken;

import com.seamless.security.guardrail.api.detector.DetectorContext;
import com.seamless.security.guardrail.api.detector.Hit;
import com.seamless.security.guardrail.api.prohibited.ProhibitedLibrary;
import com.seamless.security.guardrail.core.detector.ProhibitedEntryDetector;
import com.seamless.security.guardrail.core.util.CollectionUtils;
import com.seamless.security.guardrail.core.util.StringUtils;
import com.seamless.security.guardrail.text.similarity.SimilarityMatch;
import com.seamless.security.guardrail.text.similarity.SimilarityMatcher;

/**
 * 基于相似度匹配的检测器
 * <p>
 * 目前提供文本相似度与语义相似度（Embedding）的检测器
 * </p>
 *
 * @author William Qin
 **/
public class StandardSimilarityDetector extends ProhibitedEntryDetector {

	/**
	 * 分词器
	 */
	private final JiebaSegmenter segmenter;

	/**
	 * 相似度匹配器
	 */
	private final SimilarityMatcher similarityMatcher;

	/**
	 * 最大窗口大小
	 */
	private final int maxWindowSize;

	/**
	 * 参与相似度计算的最小片段长度 小于该长度的文本片段将被直接忽略
	 */
	private final int minSegmentLength;

	/**
	 * 匹配阈值
	 */
	private final double threshold;

	public StandardSimilarityDetector(String id, ProhibitedLibrary library, boolean ignoreCase,
			SimilarityMatcher similarityMatcher, int maxWindowSize, int minSegmentLength, double threshold) {
		super(id, library, ignoreCase);
		this.similarityMatcher = Objects.requireNonNull(similarityMatcher, "similarityMatcher cannot be null");
		this.maxWindowSize = Math.max(3, maxWindowSize);
		this.minSegmentLength = Math.max(2, minSegmentLength);
		this.threshold = Math.max(0.5, threshold);

		this.segmenter = new JiebaSegmenter();
	}

	/**
	 * 检测文本片段相似度
	 * <p>
	 * 分词 + 滑动窗口 => TODO 未来继续优化
	 * </p>
	 * @param context 检测上下文
	 * @return 命中列表
	 */
	@Override
	protected List<Hit> doDetect(DetectorContext context) {

		String text = context.getPayload();

		List<SegToken> tokens = segmenter.process(text, JiebaSegmenter.SegMode.INDEX);
		if (CollectionUtils.isEmpty(tokens)) {
			return Collections.emptyList();
		}

		List<Hit> hits = new ArrayList<>();
		int tokenSize = tokens.size();

		for (int i = 0; i < tokenSize; i++) {
			int startOffset = tokens.get(i).startOffset;
			// 滑动窗口生成候选片段
			for (int j = i; j < Math.min(tokenSize, i + maxWindowSize); j++) {
				int endOffset = tokens.get(j).endOffset;
				String segment = text.substring(startOffset, endOffset);

				// 无有效文本或片段长度过短，直接跳过
				if (!StringUtils.hasText(segment) || segment.length() < minSegmentLength) {
					continue;
				}

				// 相似度匹配
				List<SimilarityMatch> matches = similarityMatcher.match(segment);
				if (!CollectionUtils.isEmpty(matches)) {
					for (SimilarityMatch match : matches) {
						// 相似度低于阈值，则不进行命中
						if (match.similarity() < threshold) {
							continue;
						}

						hits.add(Hit.builder()
							.term(segment)
							.location(Hit.Location.of(startOffset, endOffset))
							.entry(match.entry())
							.confidence(match.similarity())
							.build());
					}
				}
			}
		}

		return hits;
	}

}