package com.seamless.security.access.core.spec.condition;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import com.seamless.security.access.core.spec.column.Column;
import com.seamless.security.access.core.spec.operator.CriteriaOperator;
import com.seamless.security.access.core.spec.value.Value;

/**
 * @author William Qin
 **/
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AtomicCondition implements Condition, Serializable {

	private static final long serialVersionUID = 8252257915939685021L;

	/**
	 * 字段
	 */
	private Column column;

	/**
	 * 条件操作符
	 */
	private CriteriaOperator operator = CriteriaOperator.EQ;

	/**
	 * 匹配值
	 */
	private Value match;

}