package com.seamless.security.guardrail.text.similarity.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.seamless.security.guardrail.api.prohibited.ProhibitedLibrary;
import com.seamless.security.guardrail.core.util.EmbeddingMath;
import com.seamless.security.guardrail.core.util.StringUtils;
import com.seamless.security.guardrail.text.similarity.SimilarityMatch;
import com.seamless.security.guardrail.text.similarity.SimilarityMatcher;
import com.seamless.security.guardrail.text.similarity.embedding.EmbeddingProvider;

/**
 * 简单的Embedding相似度匹配器
 *
 * @author William Qin
 **/
public class EmbeddingSimilarityMatcher implements SimilarityMatcher {

	private static final Logger logger = LoggerFactory.getLogger(EmbeddingSimilarityMatcher.class);

	/**
	 * 违规库
	 */
	private final ProhibitedLibrary library;

	private final EmbeddingProvider embeddingProvider;

	/**
	 * 词向量缓存 : 库中词 key -> embedding vector
	 */
	private final Map<String, float[]> wordEmbeddings = new ConcurrentHashMap<>();

	/**
	 * 片段 embedding 缓存
	 */
	private final Map<String, float[]> fragmentEmbeddingCache = new ConcurrentHashMap<>();

	/**
	 * 相似度阈值 达到或超过该阈值的匹配才会被视为命中
	 */
	private double similarityThreshold = 0.85;

	public EmbeddingSimilarityMatcher(ProhibitedLibrary library, EmbeddingProvider embeddingProvider) {
		this.library = Objects.requireNonNull(library, "library cannot be null");
		this.embeddingProvider = embeddingProvider;
	}

	@Override
	public List<SimilarityMatch> match(String segment) {

		// 忽略空片段
		if (!StringUtils.hasText(segment)) {
			return Collections.emptyList();
		}

		// 获取或计算 segment 向量
		float[] segmentEmbedding = getOrComputeSegmentEmbedding(segment);
		if (segmentEmbedding == null) {
			return Collections.emptyList();
		}

		List<SimilarityMatch> matches = new ArrayList<>();

		// 逐一计算余弦相似度 => TODO 未来可迁移到向量库
		for (Map.Entry<String, float[]> entry : wordEmbeddings.entrySet()) {

			String word = entry.getKey();
			float[] wordVec = entry.getValue();
			if (wordVec == null)
				continue;

			double similarity = EmbeddingMath.cosineSimilarity(wordVec, segmentEmbedding);
			if (similarity >= similarityThreshold) {
				matches.add(new SimilarityMatch(segment, library.get(word), similarity));
			}
		}

		return matches;
	}

	/**
	 * 获取或计算片段的向量
	 * <p>
	 * 缓存片段向量，减少调用Embedding模型的费用
	 * </p>
	 * @param segment 片段
	 * @return 片段的向量
	 */
	protected float[] getOrComputeSegmentEmbedding(String segment) {
		String cacheKey = segment;
		float[] vec = fragmentEmbeddingCache.get(cacheKey);
		if (vec != null)
			return vec;
		try {
			vec = embeddingProvider.embed(segment);
			if (vec != null) {
				fragmentEmbeddingCache.put(cacheKey, vec);
			}
			return vec;
		}
		catch (Exception ex) {
			logger.error("embedding failed for: " + segment + " -> " + ex.getMessage());
			return null;
		}
	}

}
