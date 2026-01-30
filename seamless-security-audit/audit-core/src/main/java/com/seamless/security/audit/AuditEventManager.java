package com.seamless.security.audit;

/**
 * @author William Qin
 **/
public interface AuditEventManager {

	void write(AuditEvent event);

}
