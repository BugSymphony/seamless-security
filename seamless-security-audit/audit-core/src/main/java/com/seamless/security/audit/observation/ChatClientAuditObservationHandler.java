package com.seamless.security.audit.observation;

import java.util.Optional;

import io.micrometer.observation.Observation;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.observation.ChatClientObservationContext;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;

import com.seamless.security.audit.AuditContextProvider;
import com.seamless.security.audit.AuditEvent;
import com.seamless.security.audit.AuditEventPublisher;
import com.seamless.security.audit.AuditEventSupport;
import com.seamless.security.audit.AuditIdProvider;
import com.seamless.security.audit.AuditPrincipalProvider;
import com.seamless.security.audit.event.AuditChatClientEvent;

/**
 * @author William Qin
 **/
public class ChatClientAuditObservationHandler extends
		ModelAuditObservationHandler<ChatClientObservationContext, AuditChatClientEvent.AuditChatClientEventBuilder> {

	public ChatClientAuditObservationHandler(AuditEventPublisher auditEventPublisher) {
		super(auditEventPublisher);
	}

	protected ChatClientAuditObservationHandler(AuditEventPublisher auditEventPublisher,
			AuditIdProvider<String> auditIdProvider, AuditContextProvider auditContextProvider,
			AuditPrincipalProvider auditPrincipalProvider) {
		super(auditEventPublisher, auditIdProvider, auditContextProvider, auditPrincipalProvider);
	}

	@Override
	public boolean supportsContext(Observation.Context context) {
		return context instanceof ChatClientObservationContext;
	}

	@Override
	protected AuditEvent.Type type() {
		return AuditEvent.Type.CHAT_CLIENT;
	}

	@Override
	protected AuditChatClientEvent.AuditChatClientEventBuilder createBuilder(ChatClientObservationContext context) {
		return AuditChatClientEvent.builder();
	}

	@Override
	protected void request(ChatClientObservationContext context,
			AuditChatClientEvent.AuditChatClientEventBuilder builder) {
		ChatClientRequest request = context.getRequest();
		if (request == null) {
			return;
		}
		// prompt
		Prompt prompt = request.prompt();
		AuditEventSupport.toAuditPrompt(prompt).ifPresent(auditPrompt -> builder.request(auditPrompt));

		// context
		Optional.ofNullable(request.context()).ifPresent(auditContext -> builder.clientContext(auditContext));
	}

	@Override
	protected void response(ChatClientObservationContext context,
			AuditChatClientEvent.AuditChatClientEventBuilder builder) {
		ChatClientResponse response = context.getResponse();
		if (response == null) {
			return;
		}
		// response
		ChatResponse chatResponse = response.chatResponse();
		AuditEventSupport.toAuditChatResponse(chatResponse)
			.ifPresent(auditChatResponse -> builder.response(auditChatResponse));

		// model 、 usage
		Optional.ofNullable(chatResponse.getMetadata()).ifPresent(meta -> {
			builder.model(meta.getModel());
			Optional.ofNullable(meta.getUsage())
				.map(AuditEventSupport::toAuditUsage)
				.ifPresent(auditUsage -> builder.usage(auditUsage));
		});

	}

}
