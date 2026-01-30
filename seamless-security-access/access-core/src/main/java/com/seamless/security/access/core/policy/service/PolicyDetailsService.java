package com.seamless.security.access.core.policy.service;

import com.seamless.security.access.core.policy.domain.Policy;

/**
 * 策略详情服务接口
 *
 * @author William Qin
 **/
public interface PolicyDetailsService {

	/**
	 * 根据策略编码查询策略定义
	 * @param policyCode 策略编码
	 * @return 策略定义
	 */
	Policy getPolicyByCode(String policyCode);

}
