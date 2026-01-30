package com.seamless.security.sample.identity.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.core.userdetails.UserDetailsService;

import com.seamless.security.access.core.policy.context.impl.ExpressionPolicyContext;
import com.seamless.security.access.core.policy.context.provider.PolicyContextProvider;
import com.seamless.security.access.core.policy.domain.Policy;
import com.seamless.security.access.core.policy.service.InMemoryPolicyDetailsService;
import com.seamless.security.access.core.spec.column.Column;
import com.seamless.security.access.core.spec.column.Field;
import com.seamless.security.access.core.spec.condition.AtomicCondition;
import com.seamless.security.access.core.spec.condition.NestedCondition;
import com.seamless.security.access.core.spec.value.ColumnValue;
import com.seamless.security.identity.core.context.SeamlessRequestContext;
import com.seamless.security.identity.core.domain.user.StandardUser;
import com.seamless.security.identity.core.service.auth.impl.InMemoryUserDetailsManager;

/**
 * @author William Qin
 **/
@Configuration
public class IdentitySampleConfig {

	private static final String[] EXCLUDED_ENDPOINTS = new String[] {
			// 排除swagger端点
			"/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", "/swagger-resources/**", "/webjars/**",
			// 排除h2控制台
			"/h2-console/**", "/actuator/**", "/error/**", };

	@Bean
	public WebSecurityCustomizer webSecurityCustomizer() {
		return (web) -> web.ignoring().requestMatchers(EXCLUDED_ENDPOINTS);
	}

	@Bean
	public UserDetailsService inMemoryUserDetailsManager() {
		return new InMemoryUserDetailsManager(
				StandardUser.withUsername("admin")
					.password("{noop}123456")
					.addAttribute("city", "上海")
					.addAttribute("school", "上海大学")
					.build(),
				StandardUser.withUsername("user01")
					.password("{noop}123456")
					.addAttribute("city", "北京")
					.addAttribute("school", "上海大学")
					.build(),
				StandardUser.withUsername("user02")
					.password("{noop}123456")
					.addAttribute("city", "上海")
					.addAttribute("school", "复旦大学")
					.build());
	}

	@Bean
	public InMemoryPolicyDetailsService policyDetailsService() {
		InMemoryPolicyDetailsService policyDetailsService = new InMemoryPolicyDetailsService();
		// 策略1
		Policy policy = new Policy();
		policy.setCode("student");
		policy.setName("学生权限");
		// 城市条件
		AtomicCondition cityCondition = new AtomicCondition();
		Column cityColumn = new Field("city", "城市");
		cityCondition.setColumn(cityColumn);
		ColumnValue cityValue = new ColumnValue(new Field("#subject.attributes['city']", "城市"));
		cityCondition.setMatch(cityValue);
		// 学校条件
		AtomicCondition schoolCondition = new AtomicCondition();
		Column schoolColumn = new Field("school", "学校");
		schoolCondition.setColumn(schoolColumn);
		ColumnValue schoolValue = new ColumnValue(new Field("#subject.attributes['school']", "学校"));
		schoolCondition.setMatch(schoolValue);
		// 组合条件
		NestedCondition nestedCondition = new NestedCondition();
		nestedCondition.setConditions(List.of(cityCondition, schoolCondition));
		policy.setCondition(nestedCondition);
		// 保存
		policyDetailsService.createPolicy(policy);

		// 策略2
		return policyDetailsService;
	}

	@Bean
	public PolicyContextProvider policyContextProvider() {
		return () -> ExpressionPolicyContext.simpleBuilder()
			.subject(SeamlessRequestContext.current().getUser())
			.build();
	}

}
