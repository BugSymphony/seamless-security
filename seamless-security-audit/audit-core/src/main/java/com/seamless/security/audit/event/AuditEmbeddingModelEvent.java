package com.seamless.security.audit.event;

import java.io.Serial;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import com.seamless.security.audit.model.AuditEmbeddingRequest;
import com.seamless.security.audit.model.AuditEmbeddingResponse;

/**
 * 嵌入模型审计事件
 *
 * @author William Qin
 **/
@SuperBuilder
@Getter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AuditEmbeddingModelEvent extends AuditModelEvent<AuditEmbeddingRequest, AuditEmbeddingResponse> {

	@Serial
	private static final long serialVersionUID = -8338984904024090100L;

	private final AuditEmbeddingRequest request;

	private final AuditEmbeddingResponse response;

	private final Integer dimensions;

}
