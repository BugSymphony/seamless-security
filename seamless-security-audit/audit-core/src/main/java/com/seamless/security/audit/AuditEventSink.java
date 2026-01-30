package com.seamless.security.audit;

/**
 * 审计接收者
 *
 * @author William Qin
 **/
public interface AuditEventSink {

	/**
	 * 是否支持此审计类型
	 * @param auditType 审计类型
	 * @return 是否支持
	 */
	boolean supports(AuditEvent.Type auditType);

	/**
	 * 接收审计事件
	 * @param auditEvent 审计事件
	 * @throws AuditException 审计异常
	 */
	void accept(AuditEvent auditEvent) throws AuditException;

}
