package com.seamless.security.audit;

import com.seamless.security.audit.model.AuditPrincipal;

/**
 * 审计用户提供者
 *
 * @author William Qin
 **/
@FunctionalInterface
public interface AuditPrincipalProvider {

	AuditPrincipal getPrincipal();

}
