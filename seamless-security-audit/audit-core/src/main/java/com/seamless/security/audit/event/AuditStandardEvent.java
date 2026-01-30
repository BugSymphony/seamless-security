package com.seamless.security.audit.event;

import java.io.Serializable;
import java.time.Instant;
import java.util.Map;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import com.seamless.security.audit.AuditEvent;
import com.seamless.security.audit.model.AuditContext;
import com.seamless.security.audit.model.AuditPrincipal;

/**
 * 标准审计事件
 *
 * @author William Qin
 **/
@SuperBuilder
@Getter
@ToString
@EqualsAndHashCode
public abstract class AuditStandardEvent<REQ, RES> implements AuditEvent<REQ, RES>, Serializable {

	private static final long serialVersionUID = -2612474847671819858L;

	/**
	 * 审计事件ID
	 */
	private final String id;

	/**
	 * 审计类型
	 */
	private final Type type;

	/**
	 * 操作模块名称
	 */
	private final String module;

	/**
	 * 操作名称
	 */
	private final String operation;

	/**
	 * 操作主体信息
	 */
	private final AuditPrincipal principal;

	/**
	 * 调用的会话上下文信息
	 */
	private final AuditContext context;

	/**
	 * 开始时间戳
	 */
	private final Instant startTime;

	/**
	 * 结束时间戳
	 */
	private final Instant endTime;

	/**
	 * 操作状态，成功、失败、超时、中断
	 */
	private Status status;

	/**
	 * 错误信息
	 */
	private final String errorMessage;

	/**
	 * 额外信息
	 */
	private final Map<String, Object> extras;

}
