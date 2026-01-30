package com.seamless.security.guardrail.core.risk.severity;

import com.seamless.security.guardrail.api.model.Severity;

/**
 * @author William Qin
 **/
public interface SeverityScoreProvider {

	double scoreOf(Severity severity);

}
