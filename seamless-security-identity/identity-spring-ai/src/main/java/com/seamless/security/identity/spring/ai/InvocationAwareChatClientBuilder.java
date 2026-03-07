package com.seamless.security.identity.spring.ai;

import java.nio.charset.Charset;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.template.TemplateRenderer;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.core.io.Resource;

import com.seamless.security.identity.api.IdentityProvider;
import com.seamless.security.identity.api.AuthorizationResolver;
import com.seamless.security.identity.api.Authority;
import com.seamless.security.identity.api.Identity;

/**
 * @author William Qin
 **/
public class InvocationAwareChatClientBuilder implements ChatClient.Builder {

	private final ChatClient.Builder delegate;

	private IdentityProvider<Identity> userProvider;

	private IdentityProvider<Identity> robotProvider;

	private AuthorizationResolver<Identity, Identity, Authority> authorizationResolver;

	public InvocationAwareChatClientBuilder(ChatClient.Builder delegate) {
		this.delegate = Objects.requireNonNull(delegate, "delegate must not be null");
	}

	public InvocationAwareChatClientBuilder userProvider(IdentityProvider<Identity> userProvider) {
		this.userProvider = userProvider;
		return this;
	}

	public InvocationAwareChatClientBuilder robotProvider(IdentityProvider<Identity> robotProvider) {
		this.robotProvider = robotProvider;
		return this;
	}

	public InvocationAwareChatClientBuilder authorizationResolver(
			AuthorizationResolver<Identity, Identity, Authority> authorizationResolver) {
		this.authorizationResolver = authorizationResolver;
		return this;
	}

	// ==================================
	// 原始方法
	// ===================================

	@Override
	public ChatClient.Builder defaultAdvisors(Advisor... advisors) {
		delegate.defaultAdvisors(advisors);
		return this;
	}

	@Override
	public ChatClient.Builder defaultAdvisors(Consumer<ChatClient.AdvisorSpec> advisorSpecConsumer) {
		delegate.defaultAdvisors(advisorSpecConsumer);
		return this;
	}

	@Override
	public ChatClient.Builder defaultAdvisors(List<Advisor> advisors) {
		delegate.defaultAdvisors(advisors);
		return this;
	}

	@Override
	public ChatClient.Builder defaultOptions(ChatOptions chatOptions) {
		delegate.defaultOptions(chatOptions);
		return this;
	}

	@Override
	public ChatClient.Builder defaultUser(String text) {
		delegate.defaultUser(text);
		return this;
	}

	@Override
	public ChatClient.Builder defaultUser(Resource text, Charset charset) {
		delegate.defaultUser(text, charset);
		return this;
	}

	@Override
	public ChatClient.Builder defaultUser(Resource text) {
		delegate.defaultUser(text);
		return this;
	}

	@Override
	public ChatClient.Builder defaultUser(Consumer<ChatClient.PromptUserSpec> userSpecConsumer) {
		delegate.defaultUser(userSpecConsumer);
		return this;
	}

	@Override
	public ChatClient.Builder defaultSystem(String text) {
		delegate.defaultSystem(text);
		return this;
	}

	@Override
	public ChatClient.Builder defaultSystem(Resource text, Charset charset) {
		delegate.defaultSystem(text, charset);
		return this;
	}

	@Override
	public ChatClient.Builder defaultSystem(Resource text) {
		delegate.defaultSystem(text);
		return this;
	}

	@Override
	public ChatClient.Builder defaultSystem(Consumer<ChatClient.PromptSystemSpec> systemSpecConsumer) {
		delegate.defaultSystem(systemSpecConsumer);
		return this;
	}

	@Override
	public ChatClient.Builder defaultTemplateRenderer(TemplateRenderer templateRenderer) {
		delegate.defaultTemplateRenderer(templateRenderer);
		return this;
	}

	@Override
	public ChatClient.Builder defaultToolNames(String... toolNames) {
		delegate.defaultToolNames(toolNames);
		return this;
	}

	@Override
	public ChatClient.Builder defaultTools(Object... toolObjects) {
		delegate.defaultTools(toolObjects);
		return this;
	}

	@Override
	public ChatClient.Builder defaultToolCallbacks(ToolCallback... toolCallbacks) {
		delegate.defaultToolCallbacks(toolCallbacks);
		return this;
	}

	@Override
	public ChatClient.Builder defaultToolCallbacks(List<ToolCallback> toolCallbacks) {
		delegate.defaultToolCallbacks(toolCallbacks);
		return this;
	}

	@Override
	public ChatClient.Builder defaultToolCallbacks(ToolCallbackProvider... toolCallbackProviders) {
		delegate.defaultToolCallbacks(toolCallbackProviders);
		return this;
	}

	@Override
	public ChatClient.Builder defaultToolContext(Map<String, Object> toolContext) {
		delegate.defaultToolContext(toolContext);
		return this;
	}

	@Override
	public ChatClient.Builder clone() {
		return new InvocationAwareChatClientBuilder(delegate.clone());
	}

	@Override
	public ChatClient build() {
		return new InvocationAwareChatClient(delegate.build(), userProvider, robotProvider, authorizationResolver);
	}

}
