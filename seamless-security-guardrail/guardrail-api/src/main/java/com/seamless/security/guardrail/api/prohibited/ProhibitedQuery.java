package com.seamless.security.guardrail.api.prohibited;

import java.util.Set;

import com.seamless.security.guardrail.api.model.Severity;

/**
 * 违规查询条件
 *
 * <p>
 * 精确查询，未来留扩展点
 * </p>
 *
 * @author William Qin
 **/
public interface ProhibitedQuery {

	ProhibitedType type();

	Severity severity();

	String content();

	default Set<String> tags() {
		return Set.of();
	}

}
