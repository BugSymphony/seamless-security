package com.seamless.security.access.core.spec.condition;

import java.io.Serializable;
import java.util.List;

import lombok.Data;

import com.seamless.security.access.core.spec.operator.LogicalOperator;

/**
 * @author William Qin
 **/
@Data
public class NestedCondition implements Condition, Serializable {

	private static final long serialVersionUID = 5741954673524414639L;

	/**
	 * 逻辑运算符
	 */
	private LogicalOperator operator = LogicalOperator.AND;

	/**
	 * 子条件集合
	 */
	private List<Condition> conditions;

}
