package com.seamless.security.audit.spring.autoconfig;

import java.util.List;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import com.seamless.security.audit.AuditEventManager;
import com.seamless.security.audit.AuditEventPublisher;
import com.seamless.security.audit.AuditEventSink;
import com.seamless.security.audit.DefaultAuditEventManager;
import com.seamless.security.audit.sink.LoggerAuditEventSink;
import com.seamless.security.audit.listener.SimpleAuditEventListener;
import com.seamless.security.audit.publisher.SimpleAuditEventPublisher;
import com.seamless.security.audit.method.AuditAspect;

/**
 * @author William Qin
 **/
@AutoConfiguration
@ConditionalOnClass(AuditEventPublisher.class)
@Configuration(proxyBeanMethods = false)
@AutoConfigureBefore(AuditObservationConfiguration.class)
@Import(AuditObservationConfiguration.class)
public class AuditAutoConfiguration {

	private final ApplicationEventPublisher applicationEventPublisher;

	public AuditAutoConfiguration(ApplicationEventPublisher applicationEventPublisher) {
		this.applicationEventPublisher = applicationEventPublisher;
	}

	@ConditionalOnMissingBean
	@Bean
	public AuditEventPublisher simpleAuditEventPublisher() {
		return new SimpleAuditEventPublisher();
	}

	@ConditionalOnMissingBean
	@Bean
	public AuditEventSink auditEventSink() {
		return new LoggerAuditEventSink();
	}

	@ConditionalOnMissingBean
	@Bean
	public AuditEventManager auditEventManager(List<AuditEventSink> sinks) {
		return new DefaultAuditEventManager(sinks);
	}

	@Bean
	public SimpleAuditEventListener simpleAuditEventListener(AuditEventManager auditEventManager) {
		return new SimpleAuditEventListener(auditEventManager);
	}

	@ConditionalOnMissingBean
	@Bean
	public AuditAspect auditAspect(AuditEventPublisher auditEventPublisher) {
		return new AuditAspect(auditEventPublisher);
	}

}
