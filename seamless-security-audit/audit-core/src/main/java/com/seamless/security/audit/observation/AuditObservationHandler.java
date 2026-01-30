package com.seamless.security.audit.observation;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationHandler;

/**
 * 审计观察处理器
 *
 * @author William Qin
 **/
public interface AuditObservationHandler<T extends Observation.Context> extends ObservationHandler<T> {

	public static final String START_TIME = "startTime";

}
