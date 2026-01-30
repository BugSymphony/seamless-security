package com.seamless.security.access.jpa;

import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.Assert;

import com.seamless.security.access.core.common.util.ValueUtils;
import com.seamless.security.access.core.filter.builder.ConditionBuilder;
import com.seamless.security.access.core.policy.context.PolicyContext;
import com.seamless.security.access.core.spec.column.Column;
import com.seamless.security.access.core.spec.condition.AtomicCondition;
import com.seamless.security.access.core.spec.condition.Condition;
import com.seamless.security.access.core.spec.condition.NestedCondition;
import com.seamless.security.access.core.spec.operator.CriteriaOperator;
import com.seamless.security.access.core.spec.operator.LogicalOperator;

/**
 * JPA条件构建器
 *
 * @author William Qin
 **/
public class JpaConditionBuilder implements ConditionBuilder<Specification> {

	private static final EnumSet<CriteriaOperator> NO_VALUE_OPERATORS = EnumSet.of(CriteriaOperator.NULL,
			CriteriaOperator.NOT_NULL);

	@Override
	public Specification build(PolicyContext context, Condition condition) {
		Assert.notNull(condition, "Condition must not be null");
		return (root, query, cb) -> buildPredicate(context, condition, root, query, cb);
	}

	/* ===================== core build ===================== */

	protected Predicate buildPredicate(PolicyContext context, Condition condition, Root<?> root, CriteriaQuery<?> query,
			CriteriaBuilder cb) {

		if (condition instanceof NestedCondition nested) {
			return buildNested(context, nested, root, query, cb);
		}

		if (condition instanceof AtomicCondition atomic) {
			return buildAtomic(context, atomic, root, query, cb);
		}

		throw new IllegalArgumentException("Unsupported condition type: " + condition.getClass());
	}

	/* ===================== nested ===================== */

	protected Predicate buildNested(PolicyContext context, NestedCondition nested, Root<?> root, CriteriaQuery<?> query,
			CriteriaBuilder cb) {

		List<Predicate> predicates = nested.getConditions()
			.stream()
			.map(c -> buildPredicate(context, c, root, query, cb))
			.filter(Objects::nonNull)
			.toList();

		if (predicates.isEmpty()) {
			return null;
		}

		return nested.getOperator() == LogicalOperator.AND ? cb.and(predicates.toArray(Predicate[]::new))
				: cb.or(predicates.toArray(Predicate[]::new));
	}

	/* ===================== atomic ===================== */

	protected Predicate buildAtomic(PolicyContext context, AtomicCondition condition, Root<?> root,
			CriteriaQuery<?> query, CriteriaBuilder cb) {

		CriteriaOperator operator = condition.getOperator();
		Object value = ValueUtils.getValue(context, condition.getMatch());

		if (value == null && !NO_VALUE_OPERATORS.contains(operator)) {
			// 忽略该条件
			return null;
		}

		Path<?> path = resolvePath(root, condition.getColumn());
		return buildPredicateByOperator(cb, path, operator, value);
	}

	/* ===================== operator mapping ===================== */

	@SuppressWarnings({ "unchecked", "rawtypes" })
	protected Predicate buildPredicateByOperator(CriteriaBuilder cb, Path<?> path, CriteriaOperator operator,
			Object value) {

		return switch (operator) {
			case EQ -> cb.equal(path, value);
			case NOT_EQ -> cb.notEqual(path, value);

			case LIKE -> cb.like(path.as(String.class), "%" + value + "%");
			case NOT_LIKE -> cb.notLike(path.as(String.class), "%" + value + "%");

			case GT -> cb.greaterThan((Path<Comparable>) path, (Comparable) value);
			case GE -> cb.greaterThanOrEqualTo((Path<Comparable>) path, (Comparable) value);
			case LT -> cb.lessThan((Path<Comparable>) path, (Comparable) value);
			case LE -> cb.lessThanOrEqualTo((Path<Comparable>) path, (Comparable) value);

			case IN -> path.in(assertCollection(value));

			case BETWEEN -> {
				List<Comparable> values = assertBetweenValues(value);
				yield cb.between((Path<Comparable>) path, values.get(0), values.get(1));
			}

			case NULL -> path.isNull();
			case NOT_NULL -> path.isNotNull();

			default -> throw new IllegalArgumentException("Unsupported operator: " + operator);
		};
	}

	/* ===================== helpers ===================== */

	protected Path<?> resolvePath(Root<?> root, Column column) {
		return root.get(column.column());
	}

	private Collection<?> assertCollection(Object value) {
		Assert.isInstanceOf(Collection.class, value, "IN operator requires a collection");
		return (Collection<?>) value;
	}

	private List<Comparable> assertBetweenValues(Object value) {
		Assert.isInstanceOf(List.class, value, "BETWEEN operator requires a list");
		List<Comparable> values = (List<Comparable>) value;
		Assert.state(values.size() == 2, "BETWEEN operator requires exactly two values");
		return values;
	}

}
