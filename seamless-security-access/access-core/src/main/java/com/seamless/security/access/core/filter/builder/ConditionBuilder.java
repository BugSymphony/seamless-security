package com.seamless.security.access.core.filter.builder;

import com.seamless.security.access.core.policy.context.PolicyContext;
import com.seamless.security.access.core.spec.condition.Condition;

/**
 * 条件构建器
 *
 * @author William Qin
 **/
public interface ConditionBuilder<T> {

	/**
	 * 构建条件
	 * @param context 决策依据属性值
	 * @param condition 条件
	 * @return 条件
	 */
	T build(PolicyContext context, Condition condition);

}
