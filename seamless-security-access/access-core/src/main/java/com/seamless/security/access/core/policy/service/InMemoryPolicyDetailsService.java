package com.seamless.security.access.core.policy.service;

import java.util.HashMap;
import java.util.Map;

import com.seamless.security.access.core.policy.domain.Policy;

/**
 * 内存策略详情服务
 *
 * @author William Qin
 **/
public class InMemoryPolicyDetailsService implements PolicyDetailsService {

	private final Map<String, Policy> policies = new HashMap<>();

	@Override
	public Policy getPolicyByCode(String code) {
		return policies.get(code);
	}

	public void createPolicy(Policy policy) {
		policies.put(policy.getCode(), policy);
	}

}
