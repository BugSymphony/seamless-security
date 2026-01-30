package com.seamless.security.guardrail.text.similarity.embedding;

import java.util.List;

/**
 * 词向量接口
 *
 * @author William Qin
 **/
public interface EmbeddingProvider {

	/**
	 * embed 一个文本
	 * @param text 文本
	 * @return 词向量
	 */
	float[] embed(String text);

	/**
	 * 批量 embed
	 * @param texts 文本列表
	 * @return 词向量列表
	 */
	List<float[]> embed(List<String> texts);

}
