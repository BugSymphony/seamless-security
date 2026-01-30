package com.seamless.security.access.core.filter.provider;

import com.seamless.security.access.core.policy.context.PolicyContext;
import com.seamless.security.access.core.policy.domain.Policy;

/**
 * 数据过滤提供者
 *
 * @author William Qin
 **/
public interface DataFilterProvider<T> {

	/**
	 * 应用过滤条件
	 * @param policy 策略
	 * @param context 策略上下文
	 * @return 过滤后的条件
	 */
	T applyFilter(Policy policy, PolicyContext context);

	/**
	 * 判断是否支持该过滤类型
	 * @param type 过滤类型
	 * @return 是否支持
	 */
	default boolean supports(DataFilterType type) {
		return (type != null) ? type.equals(getType()) : false;
	}

	/**
	 * 获取过滤类型
	 * @return 过滤类型
	 */
	DataFilterType getType();

}
