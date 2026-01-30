package com.seamless.security.access.core.policy.context.contributor;

import com.seamless.security.access.core.policy.context.PolicyContext;

/**
 * 策略上下文贡献者
 *
 * @author William Qin
 **/
@FunctionalInterface
public interface PolicyContextContributor {

	PolicyContext contribute();

}
