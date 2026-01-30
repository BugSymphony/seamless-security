package com.seamless.security.audit.observation;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import io.micrometer.observation.Observation;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.observation.ChatModelObservationContext;
import org.springframework.ai.chat.prompt.Prompt;

import com.seamless.security.audit.AuditContextProvider;
import com.seamless.security.audit.AuditEvent;
import com.seamless.security.audit.AuditEventPublisher;
import com.seamless.security.audit.AuditEventSupport;
import com.seamless.security.audit.AuditIdProvider;
import com.seamless.security.audit.AuditPrincipalProvider;
import com.seamless.security.audit.event.AuditChatModelEvent;
import com.seamless.security.audit.model.AuditChatResponse;
import com.seamless.security.audit.model.AuditMessage;
import com.seamless.security.audit.model.AuditPrompt;

/**
 * @author William Qin
 **/
public class ChatModelAuditObservationHandler extends
		ModelAuditObservationHandler<ChatModelObservationContext, AuditChatModelEvent.AuditChatModelEventBuilder> {

	public ChatModelAuditObservationHandler(AuditEventPublisher auditEventPublisher) {
		super(auditEventPublisher);
	}

	protected ChatModelAuditObservationHandler(AuditEventPublisher auditEventPublisher,
			AuditIdProvider<String> auditIdProvider, AuditContextProvider auditContextProvider,
			AuditPrincipalProvider auditPrincipalProvider) {
		super(auditEventPublisher, auditIdProvider, auditContextProvider, auditPrincipalProvider);
	}

	@Override
	public boolean supportsContext(Observation.Context context) {
		return context instanceof ChatModelObservationContext;
	}

	@Override
	protected AuditEvent.Type type() {
		return AuditEvent.Type.CHAT_MODEL;
	}

	@Override
	protected AuditChatModelEvent.AuditChatModelEventBuilder createBuilder(ChatModelObservationContext context) {
		return AuditChatModelEvent.builder();
	}

	@Override
	protected void request(ChatModelObservationContext context,
			AuditChatModelEvent.AuditChatModelEventBuilder builder) {
		Prompt prompt = context.getRequest();
		AuditEventSupport.toAuditPrompt(prompt).ifPresent(auditPrompt -> builder.request(auditPrompt));
	}

	@Override
	protected void response(ChatModelObservationContext context,
			AuditChatModelEvent.AuditChatModelEventBuilder builder) {
		ChatResponse chatResponse = context.getResponse();
		// response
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
