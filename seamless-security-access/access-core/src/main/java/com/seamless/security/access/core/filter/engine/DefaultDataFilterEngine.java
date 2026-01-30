package com.seamless.security.access.core.filter.engine;

import java.util.List;

import org.springframework.util.Assert;

import com.seamless.security.access.core.filter.provider.DataFilterProvider;
import com.seamless.security.access.core.filter.provider.DataFilterType;
import com.seamless.security.access.core.policy.context.PolicyContext;
import com.seamless.security.access.core.policy.context.provider.PolicyContextProvider;
import com.seamless.security.access.core.policy.domain.Policy;
import com.seamless.security.access.core.policy.service.PolicyDetailsService;

/**
 * 数据过滤引擎实现
 *
 * @author William Qin
 **/
public class DefaultDataFilterEngine implements DataFilterEngine {

	/**
	 * 策略详情服务
	 * <p>
	 * 用于根据策略编码查询策略定义（ DB / 配置中心 ）
	 */
	private final PolicyDetailsService policyDetailsService;

	/**
	 * 策略上下文提供者
	 * <p>
	 * 基于 ThreadLocal / RequestContext 的 Provider
	 */
	private final PolicyContextProvider policyContextProvider;

	/**
	 * 数据过滤提供者列表
	 * <p>
	 * 每个 Provider 对应一种数据访问模型（JPA / MyBatis / SQL / ES 等）
	 */
	private final List<DataFilterProvider> dataFilterProviders;

	public DefaultDataFilterEngine(PolicyDetailsService policyDetailsService,
			PolicyContextProvider policyContextProvider, List<DataFilterProvider> dataFilterProviders) {
		this.policyDetailsService = policyDetailsService;
		this.policyContextProvider = policyContextProvider;
		this.dataFilterProviders = dataFilterProviders;
	}

	@Override
	public <T> T doFilter(DataFilterType type, String policyCode) {
		PolicyContext context = policyContextProvider.getContext();
		Assert.notNull(context, "PolicyContext cannot be null. Please ensure context is properly initialized.");
		return doFilter(type, policyCode, context);
	}

	@Override
	@SuppressWarnings("unchecked")
	public <T> T doFilter(DataFilterType type, String policyCode, PolicyContext context) {

		Assert.notNull(type, "DataFilterType must not be null.");
		Assert.hasText(policyCode, "Policy code must not be empty.");
		Assert.notNull(context, "PolicyContext must not be null.");

		Policy policy = policyDetailsService.getPolicyByCode(policyCode);
		if (policy == null) {
			return null;
		}

		Assert.notNull(policy.getCondition(), "Policy[" + policyCode + "] condition must not be null.");

		for (DataFilterProvider provider : dataFilterProviders) {
			if (provider.supports(type)) {

				return (T) provider.applyFilter(policy, context);
			}
		}

		throw new IllegalStateException("No DataFilterProvider found for DataFilterType: " + type);
	}

}
