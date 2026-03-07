package com.seamless.security.audit.spring.autoconfig;

import io.micrometer.observation.ObservationRegistry;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.seamless.security.audit.AuditEventPublisher;
import com.seamless.security.audit.observation.AuditObservationHandler;
import com.seamless.security.audit.observation.AuditObservationRegistryPostProcessor;
import com.seamless.security.audit.observation.ChatClientAuditObservationHandler;
import com.seamless.security.audit.observation.ChatModelAuditObservationHandler;
import com.seamless.security.audit.observation.EmbeddingModelAuditObservationHandler;
import com.seamless.security.audit.observation.ImageModelAuditObservationHandler;
import com.seamless.security.audit.observation.ToolAuditObservationHandler;

/**
 * @author William Qin
 **/
@Configuration(proxyBeanMethods = false)
public class AuditObservationConfiguration {

	@ConditionalOnMissingBean
	@Bean
	public ChatClientAuditObservationHandler chatClientAuditObservationHandler(
			AuditEventPublisher auditEventPublisher) {
		return new ChatClientAuditObservationHandler(auditEventPublisher);
	}

	@ConditionalOnMissingBean
	@Bean
	public ChatModelAuditObservationHandler chatModelAuditObservationHandler(AuditEventPublisher auditEventPublisher) {
		return new ChatModelAuditObservationHandler(auditEventPublisher);
	}

	@ConditionalOnMissingBean
	@Bean
	public EmbeddingModelAuditObservationHandler embeddingModelAuditObservationHandler(
			AuditEventPublisher auditEventPublisher) {
		return new EmbeddingModelAuditObservationHandler(auditEventPublisher);
	}

	// @Bean
	public ImageModelAuditObservationHandler imageModelAuditObservationHandler() {
		return new ImageModelAuditObservationHandler();
	}

	@ConditionalOnMissingBean
	@Bean
	public ToolAuditObservationHandler toolAuditObservationHandler(AuditEventPublisher auditEventPublisher) {
		return new ToolAuditObservationHandler(auditEventPublisher);
	}

	@ConditionalOnMissingBean
	@Bean
	public AuditObservationRegistryPostProcessor auditObservationRegistryPostProcessor(
			ObjectProvider<AuditObservationHandler<?>> auditObservationHandlers) {
		return new AuditObservationRegistryPostProcessor(auditObservationHandlers);
	}

	@ConditionalOnMissingBean(ObservationRegistry.class)
	@Bean
	public ObservationRegistry observationRegistry() {
		return ObservationRegistry.create();
	}

}
