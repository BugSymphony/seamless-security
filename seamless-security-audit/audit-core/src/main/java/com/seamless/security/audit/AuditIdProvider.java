package com.seamless.security.audit;

import java.util.UUID;

/**
 * @author William Qin
 **/
@FunctionalInterface
public interface AuditIdProvider<T> {

	AuditIdProvider<String> DEFAULT = () -> UUID.randomUUID().toString();

	T generateId();

}
