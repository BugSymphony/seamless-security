package com.seamless.security.audit;

/**
 * 审计事件发布器，比如spring事件发布器、Kafka事件发布器等
 *
 * @author William Qin
 **/
public interface AuditEventPublisher {

	public void publish(AuditEvent audit);

}
