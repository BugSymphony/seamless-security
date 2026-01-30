package com.seamless.security.guardrail.api.detector;

import java.util.List;

import lombok.Builder;

/**
 * 检测结果
 *
 * @author William Qin
 **/
@Builder
public record DetectorResult(
		/**
		 * 检测器ID
		 */
		String detectorId,

		/**
		 * 命中片段列表
		 */
		List<Hit> hits,

		/**
		 * 检测文本长度
		 */
		long length) {

	/**
	 * 获取命中片段数量
	 * @return 命中片段数量
	 */
	public int getCount() {
		return hits != null ? hits.size() : 0;
	}

	/**
	 * 未命中
	 * @param detectorId 检测器ID
	 * @return 检测结果
	 */
	public static DetectorResult missed(String detectorId) {
		return new DetectorResult(detectorId, null, 0);
	}

	public static DetectorResult of(String detectorId, List<Hit> hits, long length) {
		return new DetectorResult(detectorId, hits, length);
	}

}
