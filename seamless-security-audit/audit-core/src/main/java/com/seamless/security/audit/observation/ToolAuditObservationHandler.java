package com.seamless.security.audit.observation;

import java.util.Optional;

import io.micrometer.observation.Observation;
import org.springframework.ai.tool.metadata.ToolMetadata;
import org.springframework.ai.tool.observation.ToolCallingObservationContext;

import com.seamless.security.audit.AuditContextProvider;
import com.seamless.security.audit.AuditEvent;
import com.seamless.security.audit.AuditEventPublisher;
import com.seamless.security.audit.AuditIdProvider;
import com.seamless.security.audit.AuditPrincipalProvider;
import com.seamless.security.audit.event.AuditToolEvent;
import com.seamless.security.audit.model.AuditToolRequest;

/**
 * @author William Qin
 **/
public class ToolAuditObservationHandler
		extends ModelAuditObservationHandler<ToolCallingObservationContext, AuditToolEvent.AuditToolEventBuilder> {

	public ToolAuditObservationHandler(AuditEventPublisher auditEventPublisher) {
		super(auditEventPublisher);
	}

	protected ToolAuditObservationHandler(AuditEventPublisher auditEventPublisher,
			AuditIdProvider<String> auditIdProvider, AuditContextProvider auditContextProvider,
			AuditPrincipalProvider auditPrincipalProvider) {
		super(auditEventPublisher, auditIdProvider, auditContextProvider, auditPrincipalProvider);
	}

	@Override
	public boolean supportsContext(Observation.Context context) {
		return context instanceof ToolCallingObservationContext;
	}

	@Override
	protected AuditEvent.Type type() {
		return AuditEvent.Type.TOOL;
	}

	@Override
	protected AuditToolEvent.AuditToolEventBuilder createBuilder(ToolCallingObservationContext context) {
		return AuditToolEvent.builder();
	}

	@Override
	protected void request(ToolCallingObservationContext context, AuditToolEvent.AuditToolEventBuilder builder) {
		Optional.ofNullable(context.getToolDefinition())
			.ifPresent(toolDefinition -> builder.request(new AuditToolRequest(toolDefinition.name(),
					toolDefinition.description(), context.getToolCallArguments())));
	}

	@Override
	protected void response(ToolCallingObservationContext context, AuditToolEvent.AuditToolEventBuilder builder) {
		builder.response(context.getToolCallResult());
	}

	@Override
	protected void postStop(ToolCallingObservationContext context, AuditToolEvent.AuditToolEventBuilder builder) {
		Optional.ofNullable(context.getToolMetadata()).map(ToolMetadata::returnDirect).ifPresent(builder::returnDirect);
	}

}
