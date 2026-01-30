package com.seamless.security.audit.listener;

import java.util.Objects;

import org.springframework.context.event.EventListener;
import org.springframework.util.Assert;

import com.seamless.security.audit.AuditEvent;
import com.seamless.security.audit.AuditEventManager;
import com.seamless.security.audit.event.SpringAuditEvent;

/**
 * 简单spring审计事件监听器
 *
 * @author William Qin
 **/
public class SimpleAuditEventListener {

	private final AuditEventManager auditEventManager;

	public SimpleAuditEventListener(AuditEventManager auditEventManager) {
		this.auditEventManager = Objects.requireNonNull(auditEventManager, "AuditEventManager cannot be null!");
	}

	@EventListener
	public void onAuditEvent(SpringAuditEvent event) {
		AuditEvent auditEvent = event.getAuditEvent();
		Assert.notNull(auditEvent, "AuditEvent cannot be null!");
		auditEventManager.write(auditEvent);
	}

}
