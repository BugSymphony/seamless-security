package com.seamless.security.sample.identity.agent.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.seamless.security.identity.api.IdentityProvider;
import com.seamless.security.identity.api.AuthorizationResolver;
import com.seamless.security.identity.api.Authority;
import com.seamless.security.identity.api.Identity;
import com.seamless.security.identity.spring.ai.InvocationAwareChatClient;
import com.seamless.security.sample.identity.agent.agent.CopyWriterAgent;
import com.seamless.security.sample.identity.agent.agent.DataAnalystAgent;
import com.seamless.security.sample.identity.agent.agent.RiskControlAgent;
import com.seamless.security.sample.identity.agent.tool.BudgetTool;

/**
 * @author William Qin
 **/
@Configuration
public class ChatClientConfig {

	// 可以直接使用 InvocationAwareChatClient 构造 ChatClient
	// @Bean
	// public ChatClient.Builder identiyChatClientBuilder(ChatModel chatModel) {
	// return InvocationAwareChatClient.builder(ChatClient.builder(chatModel));
	// }

	@Bean
	InvocationAwareChatClient analystClient(ChatClient.Builder builder,
			@Qualifier("analystRobotProvider") IdentityProvider<Identity> analystRobotProvider,
			AuthorizationResolver<Identity, Identity, Authority> resolver) {
		return new InvocationAwareChatClient(builder.build(), null, analystRobotProvider, resolver);
	}

	@Bean
	InvocationAwareChatClient copyClient(ChatClient.Builder builder, DataAnalystAgent dataAnalystAgent,
			@Qualifier("copyRobotProvider") IdentityProvider<Identity> copyRobotProvider,
			AuthorizationResolver<Identity, Identity, Authority> resolver) {

		return new InvocationAwareChatClient(builder.defaultTools(dataAnalystAgent).build(), null, copyRobotProvider,
				resolver);
	}

	@Bean
	InvocationAwareChatClient riskClient(ChatClient.Builder builder,
			@Qualifier("riskRobotProvider") IdentityProvider<Identity> riskRobotProvider,
			AuthorizationResolver<Identity, Identity, Authority> resolver) {
		return new InvocationAwareChatClient(builder.build(), null, riskRobotProvider, resolver);
	}

	@Bean
	InvocationAwareChatClient plannerClient(ChatClient.Builder builder,
			@Qualifier("userProvider") IdentityProvider<Identity> userProvider,
			@Qualifier("planRobotProvider") IdentityProvider<Identity> planRobotProvider,
			AuthorizationResolver<Identity, Identity, Authority> resolver,
			// tools
			CopyWriterAgent copyWriterAgent, RiskControlAgent riskControlAgent, BudgetTool budgetTool) {

		return new InvocationAwareChatClient(
				builder.defaultTools(copyWriterAgent, riskControlAgent, budgetTool).build(), userProvider,
				planRobotProvider, resolver);
	}

}
