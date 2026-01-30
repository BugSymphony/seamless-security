package com.seamless.security.guardrail.api.detector;

import lombok.Builder;

import com.seamless.security.guardrail.api.prohibited.ProhibitedEntry;

/**
 * 命中
 *
 * @author William Qin
 **/
@Builder
public record Hit(
		/**
		 * 命中片段
		 */
		Object term,

		/**
		 * 命中片段位置
		 */
		Location location,

		/**
		 * 命中片段对应的违规项
		 */
		ProhibitedEntry entry,

		/**
		 * 命中片段的置信度
		 * <p>
		 * 用于表示匹配的相似度，默认为1.0
		 * </p>
		 */
		Double confidence) {

	public Hit {
		if (confidence == null)
			confidence = 1.0;
	}

	public static Hit of(Object term, Location location, ProhibitedEntry entry, Double confidence) {
		return new Hit(term, location, entry, confidence);
	}

	public static Hit of(Object term, Location location, ProhibitedEntry entry) {
		return new Hit(term, location, entry, 1.0);
	}

	/**
	 * 获取命中片段
	 * @param <T> 命中片段类型
	 * @return 命中片段
	 */
	public <T> T getTerm() {
		return (T) term;
	}

	public int start() {
		return location == null ? -1 : location.start;
	}

	public int end() {
		return location == null ? -1 : location.end;
	}

	/**
	 * 命中片段位置
	 */
	public record Location(
			/**
			 * 命中片段的起始位置
			 */
			int start, /**
						 * 命中片段的结束位置
						 */
			int end) {

		public static Location of(int start, int end) {
			return new Location(start, end);
		}
	}

}
