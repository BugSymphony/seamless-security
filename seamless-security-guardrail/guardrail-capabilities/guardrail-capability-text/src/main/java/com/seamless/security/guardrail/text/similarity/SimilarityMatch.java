package com.seamless.security.guardrail.text.similarity;

import com.seamless.security.guardrail.api.prohibited.ProhibitedEntry;

/**
 * 相似度匹配项
 *
 * @author William Qin
 **/
public record SimilarityMatch(String text, ProhibitedEntry entry, double similarity) {
}
