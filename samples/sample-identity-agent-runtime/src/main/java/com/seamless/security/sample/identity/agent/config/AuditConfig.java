package com.seamless.security.sample.identity.agent.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.seamless.security.audit.AuditEventPublisher;
import com.seamless.security.audit.AuditIdProvider;
import com.seamless.security.audit.AuditPrincipalProvider;
import com.seamless.security.audit.method.AuditAspect;
import com.seamless.security.audit.model.AuditPrincipal;
import com.seamless.security.audit.observation.ChatClientAuditObservationHandler;
import com.seamless.security.audit.observation.ChatModelAuditObservationHandler;
import com.seamless.security.audit.observation.ToolAuditObservationHandler;
import com.seamless.security.identity.api.IdentityProvider;
import com.seamless.security.identity.api.Identity;
import com.seamless.security.identity.api.IdentityType;
import com.seamless.security.identity.core.invocation.InvocationContextHolder;

/**
 * 审计配置
 * <p>
 * 验证委托身份功能
 * </p>
 *
 * @author William Qin
 **/
@Configuration
public class AuditConfig {

	@Bean
	public AuditPrincipalProvider auditPrincipalProvider(
			@Qualifier("userProvider") IdentityProvider<Identity> userProvider) {
		return () -> {
			Identity identity = InvocationContextHolder.getContext().identity().orElseGet(userProvider);
			return identity.type() == IdentityType.USER
					? new AuditPrincipal(AuditPrincipal.PrincipalType.USER, identity.toString(), null)
					: new AuditPrincipal(AuditPrincipal.PrincipalType.BOT, identity.toString(), null);
		};
	}

	@Bean
	public AuditAspect auditAspect(AuditEventPublisher auditEventPublisher,
			AuditPrincipalProvider auditPrincipalProvider) {
		return new AuditAspect(auditEventPublisher, AuditIdProvider.DEFAULT, null, auditPrincipalProvider);
	}

	@Bean
	public ChatClientAuditObservationHandler chatClientAuditObservationHandler(AuditEventPublisher auditEventPublisher,
			AuditPrincipalProvider auditPrincipalProvider) {
		return new ChatClientAuditObservationHandler(auditEventPublisher, null, null, auditPrincipalProvider);
	}

	@Bean
	public ToolAuditObservationHandler toolAuditObservationHandler(AuditEventPublisher auditEventPublisher,
			AuditPrincipalProvider auditPrincipalProvider) {
		return new ToolAuditObservationHandler(auditEventPublisher, null, null, auditPrincipalProvider);
	}

	@Bean
	public ChatModelAuditObservationHandler chatModelAuditObservationHandler(AuditEventPublisher auditEventPublisher,
			AuditPrincipalProvider auditPrincipalProvider) {
		return new ChatModelAuditObservationHandler(auditEventPublisher, null, null, auditPrincipalProvider);
	}

}
