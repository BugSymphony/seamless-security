package com.seamless.security.audit.observation;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import io.micrometer.observation.Observation;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.embedding.EmbeddingResponseMetadata;
import org.springframework.ai.embedding.EmbeddingResultMetadata;
import org.springframework.ai.embedding.observation.EmbeddingModelObservationContext;

import com.seamless.security.audit.AuditContextProvider;
import com.seamless.security.audit.AuditEvent;
import com.seamless.security.audit.AuditEventPublisher;
import com.seamless.security.audit.AuditEventSupport;
import com.seamless.security.audit.AuditIdProvider;
import com.seamless.security.audit.AuditPrincipalProvider;
import com.seamless.security.audit.event.AuditEmbeddingModelEvent;
import com.seamless.security.audit.model.AuditEmbedding;
import com.seamless.security.audit.model.AuditEmbeddingRequest;
import com.seamless.security.audit.model.AuditEmbeddingResponse;

/**
 * @author William Qin
 **/
public class EmbeddingModelAuditObservationHandler extends
		ModelAuditObservationHandler<EmbeddingModelObservationContext, AuditEmbeddingModelEvent.AuditEmbeddingModelEventBuilder> {

	public EmbeddingModelAuditObservationHandler(AuditEventPublisher auditEventPublisher) {
		super(auditEventPublisher);
	}

	protected EmbeddingModelAuditObservationHandler(AuditEventPublisher auditEventPublisher,
			AuditIdProvider<String> auditIdProvider, AuditContextProvider auditContextProvider,
			AuditPrincipalProvider auditPrincipalProvider) {
		super(auditEventPublisher, auditIdProvider, auditContextProvider, auditPrincipalProvider);
	}

	@Override
	protected AuditEvent.Type type() {
		return AuditEvent.Type.EMBEDDING_MODEL;
	}

	@Override
	public boolean supportsContext(Observation.Context context) {
		return context instanceof EmbeddingModelObservationContext;
	}

	@Override
	protected AuditEmbeddingModelEvent.AuditEmbeddingModelEventBuilder createBuilder(
			EmbeddingModelObservationContext context) {
		return AuditEmbeddingModelEvent.builder().type(AuditEvent.Type.EMBEDDING_MODEL);
	}

	@Override
	protected void request(EmbeddingModelObservationContext context,
			AuditEmbeddingModelEvent.AuditEmbeddingModelEventBuilder builder) {
		EmbeddingRequest request = context.getRequest();
		AuditEmbeddingRequest auditRequest = new AuditEmbeddingRequest(request.getInstructions());
		builder.request(auditRequest);
	}

	@Override
	protected void response(EmbeddingModelObservationContext context,
			AuditEmbeddingModelEvent.AuditEmbeddingModelEventBuilder builder) {
		EmbeddingResponse r = context.getResponse();
		Optional.ofNullable(r).ifPresent(response -> {
			Optional.ofNullable(toAuditEmbeddingResponse(response.getResults())).ifPresent(builder::response);

			EmbeddingResponseMetadata meta = response.getMetadata();
			if (meta != null) {
				builder.model(meta.getModel());
				Optional.ofNullable(meta.getUsage()).map(AuditEventSupport::toAuditUsage).ifPresent(builder::usage);
			}
		});

	}

	private AuditEmbeddingResponse toAuditEmbeddingResponse(List<Embedding> results) {
		if (results == null)
			return null;
		List<AuditEmbedding> embeddings = results.stream().map(e -> {
			EmbeddingResultMetadata m = e.getMetadata();
			if (m == null)
				return null;
			return new AuditEmbedding(e.getIndex(), m.getModalityType().name(), m.getDocumentId(),
					m.getMimeType().toString(), m.getDocumentData());
		}).filter(Objects::nonNull).collect(Collectors.toList());
		return embeddings.isEmpty() ? null : new AuditEmbeddingResponse(embeddings);
	}

}
