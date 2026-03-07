package com.seamless.security.sample.identity.agent.util;

import org.springframework.stereotype.Component;

import com.seamless.security.identity.api.DelegationChain;
import com.seamless.security.identity.api.InvocationContext;
import com.seamless.security.identity.api.SeamlessIdentity;
import com.seamless.security.identity.core.invocation.InvocationContextHolder;

/**
 * @author William Qin
 **/
@Component
public class InvocationAuditLogger {

	public void logCurrent() {

		InvocationContext context = InvocationContextHolder.getContext();

		context.identity().ifPresent(identity -> {

			if (identity instanceof SeamlessIdentity seamless) {

				DelegationChain chain = seamless.delegationChain();

				System.out.println("===== Invocation Audit =====");
				System.out.println("Principal : " + seamless.principal().name());
				System.out.println("Executor  : " + seamless.executor().name());
				System.out.println("Depth     : " + chain.depth());

				System.out.println("Chain     : ");
				chain.path().stream().forEach(node -> System.out.println("   -> " + node.name()));

				System.out.println("============================");
			}
		});
	}

}