package com.seamless.security.access.spring.ai;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.ai.vectorstore.filter.Filter;

import com.seamless.security.access.core.common.util.ValueUtils;
import com.seamless.security.access.core.filter.provider.DataFilterProvider;
import com.seamless.security.access.core.filter.provider.DataFilterType;
import com.seamless.security.access.core.policy.context.PolicyContext;
import com.seamless.security.access.core.policy.domain.Policy;
import com.seamless.security.access.core.spec.condition.AtomicCondition;
import com.seamless.security.access.core.spec.condition.Condition;
import com.seamless.security.access.core.spec.condition.NestedCondition;
import com.seamless.security.access.core.spec.operator.CriteriaOperator;
import com.seamless.security.access.core.spec.operator.LogicalOperator;

/**
 * 向量数据库数据过滤提供者
 *
 * @author William Qin
 **/
public class VectorstoreDataFilterProvider implements DataFilterProvider<Filter.Expression> {

	@Override
	public Filter.Expression applyFilter(Policy policy, PolicyContext context) {
		Condition condition = policy.getCondition();
		if (condition == null) {
			return null;
		}
		return build(context, condition);
	}

	@Override
	public DataFilterType getType() {
		return DataFilterType.SPRING_AI_VECTORSTORE;
	}

	/* ================= core build ================= */

	protected Filter.Expression build(PolicyContext context, Condition condition) {

		if (condition instanceof NestedCondition nested) {
			return buildNested(context, nested);
		}

		if (condition instanceof AtomicCondition atomic) {
			return buildAtomic(context, atomic);
		}

		throw new IllegalArgumentException("Unsupported condition type: " + condition.getClass());
	}

	/* ================= nested ================= */

	protected Filter.Expression buildNested(PolicyContext context, NestedCondition nested) {

		List<Filter.Expression> expressions = nested.getConditions()
			.stream()
			.map(c -> build(context, c))
			.filter(Objects::nonNull)
			.collect(Collectors.toList());

		if (expressions.isEmpty()) {
			return null;
		}

		Filter.ExpressionType type = nested.getOperator() == LogicalOperator.AND ? Filter.ExpressionType.AND
				: Filter.ExpressionType.OR;

		// 多条件 -> 左结合
		Filter.Expression current = expressions.get(0);
		for (int i = 1; i < expressions.size(); i++) {
			current = new Filter.Expression(type, current, expressions.get(i));
		}

		return current;
	}

	/* ================= atomic ================= */

	protected Filter.Expression buildAtomic(PolicyContext context, AtomicCondition condition) {

		Object value = ValueUtils.getValue(context, condition.getMatch());
		CriteriaOperator operator = condition.getOperator();

		// 无值操作符
		if (value == null && !isNoValueOperator(operator)) {
			return null;
		}

		Filter.Key key = new Filter.Key(condition.getColumn().column());

		return switch (operator) {

			case EQ -> expr(Filter.ExpressionType.EQ, key, value);
			case NOT_EQ -> expr(Filter.ExpressionType.NE, key, value);

			case GT -> expr(Filter.ExpressionType.GT, key, value);
			case GE -> expr(Filter.ExpressionType.GTE, key, value);
			case LT -> expr(Filter.ExpressionType.LT, key, value);
			case LE -> expr(Filter.ExpressionType.LTE, key, value);

			case IN -> {
				assert value instanceof Collection;
				yield expr(Filter.ExpressionType.IN, key, value);
			}

			case NOT_IN -> {
				assert value instanceof Collection;
				yield expr(Filter.ExpressionType.NIN, key, value);
			}

			case NULL -> new Filter.Expression(Filter.ExpressionType.EQ, key, new Filter.Value(null));

			case NOT_NULL -> new Filter.Expression(Filter.ExpressionType.NE, key, new Filter.Value(null));

			default -> throw new IllegalArgumentException("Unsupported operator: " + operator);
		};
	}

	/* ================= helpers ================= */

	private boolean isNoValueOperator(CriteriaOperator operator) {
		return operator == CriteriaOperator.NULL || operator == CriteriaOperator.NOT_NULL;
	}

	private Filter.Expression expr(Filter.ExpressionType type, Filter.Key key, Object value) {

		return new Filter.Expression(type, key, new Filter.Value(value));
	}

}
