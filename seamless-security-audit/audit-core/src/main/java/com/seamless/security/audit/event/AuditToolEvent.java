package com.seamless.security.audit.event;

import java.io.Serial;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import com.seamless.security.audit.model.AuditToolRequest;

/**
 * 工具调用事件
 *
 * @author William Qin
 **/
@SuperBuilder
@Getter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AuditToolEvent extends AuditStandardEvent<AuditToolRequest, String> {

	@Serial
	private static final long serialVersionUID = 5204722866190548000L;

	private final AuditToolRequest request;

	private final String response;

	private final boolean returnDirect;

}
