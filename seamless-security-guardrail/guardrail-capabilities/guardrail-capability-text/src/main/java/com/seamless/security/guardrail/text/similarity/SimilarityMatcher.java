package com.seamless.security.guardrail.text.similarity;

import java.util.List;

/**
 * 输入文本片段相似度匹配引擎
 * <p>
 * 根据输入片段，返回可能命中的违规条目
 * </p>
 *
 * @author William Qin
 **/
public interface SimilarityMatcher {

	/**
	 * 匹配文本片段
	 * @param text 待匹配的文本片段
	 * @return 命中列表
	 */
	List<SimilarityMatch> match(String text);

}
