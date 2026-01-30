package com.seamless.security.audit.publisher;

import java.util.Objects;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationEventPublisherAware;
import org.springframework.util.Assert;

import com.seamless.security.audit.AuditEvent;
import com.seamless.security.audit.AuditEventPublisher;
import com.seamless.security.audit.event.SpringAuditEvent;

/**
 * spring 审计事件发布器实现
 *
 * @author William Qin
 **/
public class SimpleAuditEventPublisher
		implements AuditEventPublisher, ApplicationEventPublisherAware, InitializingBean {

	private ApplicationEventPublisher delegate;

	@Override
	public void setApplicationEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
		this.delegate = Objects.requireNonNull(applicationEventPublisher);
	}

	@Override
	public void afterPropertiesSet() throws Exception {
		Assert.notNull(delegate, "ApplicationEventPublisher cannot be null");
	}

	@Override
	public void publish(AuditEvent audit) {
		delegate.publishEvent(new SpringAuditEvent(audit));
	}

}
