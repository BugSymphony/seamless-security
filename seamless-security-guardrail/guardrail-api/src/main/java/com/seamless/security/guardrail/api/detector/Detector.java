package com.seamless.security.guardrail.api.detector;

import com.seamless.security.guardrail.api.prohibited.ProhibitedLibrary;

/**
 * 违规检测器接口
 *
 * <p>
 * Detector 必须是：
 * <ul>
 * <li>无状态</li>
 * <li>线程安全</li>
 * </ul>
 * </p>
 *
 * @author William Qin
 */
public interface Detector {

	/**
	 * 获取检测器ID
	 * @return 检测器ID
	 */
	default String getId() {
		return getClass().getName() + "@" + Integer.toHexString(hashCode());
	}

	/**
	 * 设置检测器ID
	 * @param id 检测器ID
	 */
	void setId(String id);

	/**
	 * 设置违规库
	 * @param library 违规库】
	 */
	default void setProhibitedLibrary(ProhibitedLibrary library) {

	}

	/**
	 * 执行检测
	 * @param context 检测上下文
	 * @return 检测结果
	 */
	DetectorResult detect(DetectorContext context);

}