package com.seamless.security.access.core.filter.engine;

import com.seamless.security.access.core.filter.provider.DataFilterType;
import com.seamless.security.access.core.policy.context.PolicyContext;

/**
 * 数据过滤引擎
 *
 * @author William
 */
public interface DataFilterEngine {

	/**
	 * 执行数据过滤
	 * @param type 数据过滤类型
	 * @param policyCode 数据过滤策略
	 * @param <T> 条件类型
	 * @return 过滤后的条件
	 */
	<T> T doFilter(DataFilterType type, String policyCode);

	/**
	 * 执行数据过滤
	 * @param type 数据过滤类型
	 * @param policyCode 数据过滤策略
	 * @param context 策略上下文
	 * @param <T> 条件类型
	 * @return 过滤后的条件
	 */
	<T> T doFilter(DataFilterType type, String policyCode, PolicyContext context);

}
