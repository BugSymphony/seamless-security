package com.seamless.security.audit;

import java.util.List;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 默认审计事件管理器
 *
 * @author William Qin
 **/
public class DefaultAuditEventManager implements AuditEventManager {

	private static final Logger log = LoggerFactory.getLogger(DefaultAuditEventManager.class);

	private final List<AuditEventSink> sinks;

	private final boolean chain;

	public DefaultAuditEventManager(List<AuditEventSink> sinks) {
		this(sinks, false);
	}

	public DefaultAuditEventManager(List<AuditEventSink> sinks, boolean chain) {
		this.sinks = Objects.requireNonNull(sinks, "AuditEventSink cannot be null");
		this.chain = chain;
	}

	@Override
	public void write(AuditEvent event) {
		for (AuditEventSink sink : sinks) {
			if (!sink.supports(event.getType())) {
				continue;
			}
			try {
				sink.accept(event);
				if (!chain) {
					break;
				}
			}
			catch (AuditException e) {
				if (chain) {
					log.error("Failed to write audit event", e);
					continue;
				}
				throw e;
			}
		}
	}

}
