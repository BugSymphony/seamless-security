package com.seamless.security.audit.event;

import org.springframework.context.ApplicationEvent;

import com.seamless.security.audit.AuditEvent;

/**
 * @author William Qin
 **/
public class SpringAuditEvent extends ApplicationEvent {

	private final AuditEvent auditEvent;

	public SpringAuditEvent(Object source) {
		super(source);
		this.auditEvent = (AuditEvent) source;
	}

	public AuditEvent getAuditEvent() {
		return auditEvent;
	}

}
