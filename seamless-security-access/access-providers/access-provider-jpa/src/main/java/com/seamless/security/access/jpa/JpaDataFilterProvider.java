package com.seamless.security.access.jpa;

import org.springframework.data.jpa.domain.Specification;

import com.seamless.security.access.core.filter.provider.DataFilterProvider;
import com.seamless.security.access.core.filter.provider.DataFilterType;
import com.seamless.security.access.core.policy.context.PolicyContext;
import com.seamless.security.access.core.policy.domain.Policy;

/**
 * JPA数据过滤提供者
 *
 * @author William Qin
 **/
public class JpaDataFilterProvider implements DataFilterProvider<Specification> {

	private JpaConditionBuilder conditionBuilder;

	public JpaDataFilterProvider() {
		this.conditionBuilder = new JpaConditionBuilder();
	}

	public JpaDataFilterProvider(JpaConditionBuilder conditionBuilder) {
		this.conditionBuilder = conditionBuilder;
	}

	@Override
	public Specification applyFilter(Policy policy, PolicyContext attributes) {
		assert policy != null && policy.getCondition() != null && attributes != null;
		return conditionBuilder.build(attributes, policy.getCondition());
	}

	@Override
	public DataFilterType getType() {
		return DataFilterType.JPA;
	}

}
