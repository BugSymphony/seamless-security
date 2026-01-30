package com.seamless.security.sample.travel.config;

import java.io.IOException;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.zhipuai.ZhiPuAiEmbeddingModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.userdetails.UserDetailsService;

import com.seamless.security.access.core.policy.context.impl.ExpressionPolicyContext;
import com.seamless.security.access.core.policy.context.provider.PolicyContextProvider;
import com.seamless.security.access.core.policy.domain.Policy;
import com.seamless.security.access.core.policy.service.InMemoryPolicyDetailsService;
import com.seamless.security.access.core.spec.column.Field;
import com.seamless.security.access.core.spec.condition.AtomicCondition;
import com.seamless.security.access.core.spec.operator.CriteriaOperator;
import com.seamless.security.access.core.spec.value.ColumnValue;
import com.seamless.security.guardrail.api.engine.GuardrailEngine;
import com.seamless.security.guardrail.dsl.Guardrails;
import com.seamless.security.identity.core.context.SeamlessRequestContext;
import com.seamless.security.identity.core.domain.user.StandardUser;
import com.seamless.security.identity.core.service.auth.impl.InMemoryUserDetailsManager;

/**
 * @author William Qin
 **/
@Configuration
public class SeamlessConfig {

	@Bean
	public GuardrailEngine guardrailEngine() throws IOException {
		return Guardrails.fromYamlResource("dsl/guardrail.yaml");
	}

	@Bean
	@Primary
	public ChatModel primaryChatModel(DeepSeekChatModel model) {
		return model;
	}

	@Bean
	@Primary
	public EmbeddingModel primaryEmbeddingModel(ZhiPuAiEmbeddingModel model) {
		return model;
	}

	@Bean
	public UserDetailsService inMemoryUserDetailsManager() {
		return new InMemoryUserDetailsManager(

				StandardUser.withUsername("sh_user").password("{noop}123456").addAttribute("city", "上海").build(),

				StandardUser.withUsername("bj_user").password("{noop}123456").addAttribute("city", "北京").build(),

				StandardUser.withUsername("hz_user").password("{noop}123456").addAttribute("city", "杭州").build());
	}

	@Bean
	public InMemoryPolicyDetailsService policyDetailsService() {

		InMemoryPolicyDetailsService service = new InMemoryPolicyDetailsService();

		Policy policy = new Policy();
		policy.setCode("travel-city");
		policy.setName("按用户城市访问旅游知识");

		AtomicCondition cityCondition = new AtomicCondition();
		cityCondition.setColumn(new Field("city", "城市"));
		cityCondition.setMatch(new ColumnValue(new Field("#subject.attributes['city']", "用户城市")));

		policy.setCondition(cityCondition);
		service.createPolicy(policy);

		Policy policy2 = new Policy();
		policy2.setCode("travel-city-filter");
		policy2.setName("旅游知识-按城市过滤");

		policy2.setCondition(new AtomicCondition(new Field("city"), CriteriaOperator.EQ,
				new ColumnValue(new Field("#subject.attributes['city']", "用户城市"))));

		service.createPolicy(policy2);

		return service;
	}

	@Bean
	public PolicyContextProvider policyContextProvider() {
		return () -> ExpressionPolicyContext.simpleBuilder()
			.subject(SeamlessRequestContext.current().getUser())
			.build();
	}

	@Bean
	public VectorStore vectorStore(EmbeddingModel embeddingModel) {
		return SimpleVectorStore.builder(embeddingModel).build();
	}

}
