package com.seamless.security.access.core.policy.domain;

import java.io.Serializable;

import lombok.Data;

import com.seamless.security.access.core.spec.condition.Condition;

/**
 * 策略
 *
 * @author William Qin
 **/
@Data
public class Policy implements Serializable {

	private static final long serialVersionUID = -2304510578863870812L;

	/**
	 * 策略编码
	 */
	private String code;

	/**
	 * 策略名称
	 */
	private String name;

	/**
	 * 策略条件
	 */
	private Condition condition;

}
