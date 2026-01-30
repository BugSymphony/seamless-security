package com.seamless.security.audit.sink;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.seamless.security.audit.AuditEvent;
import com.seamless.security.audit.AuditEventSink;
import com.seamless.security.audit.AuditException;

/**
 * @author William Qin
 **/
public class LoggerAuditEventSink implements AuditEventSink {

	private static final Logger logger = LoggerFactory.getLogger(LoggerAuditEventSink.class);

	@Override
	public boolean supports(AuditEvent.Type auditType) {
		return true;
	}

	@Override
	public void accept(AuditEvent auditEvent) throws AuditException {
		logger.info("[AUDIT] {}", auditEvent);
	}

}
