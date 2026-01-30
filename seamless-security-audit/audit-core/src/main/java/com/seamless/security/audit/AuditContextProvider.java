package com.seamless.security.audit;

import com.seamless.security.audit.model.AuditContext;

/**
 * 审计上下文提供者
 *
 * @author William Qin
 **/
@FunctionalInterface
public interface AuditContextProvider {

	AuditContext getContext();

}
