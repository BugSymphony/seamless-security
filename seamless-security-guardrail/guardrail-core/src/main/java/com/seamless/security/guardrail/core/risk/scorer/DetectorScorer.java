package com.seamless.security.guardrail.core.risk.scorer;

import com.seamless.security.guardrail.api.detector.DetectorResult;

/**
 * 评分器接口
 *
 * @author William Qin
 **/
public interface DetectorScorer {

	/**
	 * 评分
	 * @param detectorResult 检测结果
	 * @return 评分结果
	 */
	DetectorScore score(DetectorResult detectorResult);

}
