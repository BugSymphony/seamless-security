package com.seamless.security.audit.event;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import com.seamless.security.audit.model.AuditUsage;

/**
 * 算法模型审计事件
 *
 * @author William Qin
 **/
@SuperBuilder
@Getter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public abstract class AuditModelEvent<REQ, RES> extends AuditStandardEvent<REQ, RES> {

	private static final long serialVersionUID = 6215076488660722215L;

	/**
	 * 模型名称
	 */
	private final String model;

	/**
	 * Token 使用情况
	 */
	private final AuditUsage usage;

}
