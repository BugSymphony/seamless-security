package com.seamless.security.identity.spring.ai;

import java.nio.charset.Charset;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.messages.Message;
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
public class InvocationAwareChatClientRequestSpec implements ChatClient.ChatClientRequestSpec {

	private final ChatClient.ChatClientRequestSpec delegate;

	private final IdentityProvider<Identity> userProvider;

	private final IdentityProvider<Identity> robotProvider;

	private final AuthorizationResolver<Identity, Identity, Authority> resolver;

	public InvocationAwareChatClientRequestSpec(ChatClient.ChatClientRequestSpec delegate,
			IdentityProvider<Identity> userProvider, IdentityProvider<Identity> robotProvider,
			AuthorizationResolver<Identity, Identity, Authority> resolver) {
		this.delegate = delegate;
		this.userProvider = userProvider;
		this.robotProvider = robotProvider;
		this.resolver = resolver;
	}

	// ---------- fluent methods，全部直通 ----------

	@Override
	public ChatClient.ChatClientRequestSpec advisors(Consumer<ChatClient.AdvisorSpec> consumer) {
		delegate.advisors(consumer);
		return this;
	}

	@Override
	public ChatClient.ChatClientRequestSpec advisors(Advisor... advisors) {
		delegate.advisors(advisors);
		return this;
	}

	@Override
	public ChatClient.ChatClientRequestSpec advisors(List<Advisor> advisors) {
		delegate.advisors(advisors);
		return this;
	}

	@Override
	public ChatClient.ChatClientRequestSpec messages(Message... messages) {
		delegate.messages(messages);
		return this;
	}

	@Override
	public ChatClient.ChatClientRequestSpec messages(List<Message> messages) {
		delegate.messages(messages);
		return this;
	}

	@Override
	public <T extends ChatOptions> ChatClient.ChatClientRequestSpec options(T options) {
		delegate.options(options);
		return this;
	}

	@Override
	public ChatClient.ChatClientRequestSpec toolNames(String... toolNames) {
		delegate.toolNames(toolNames);
		return this;
	}

	@Override
	public ChatClient.ChatClientRequestSpec tools(Object... toolObjects) {
		delegate.tools(toolObjects);
		return this;
	}

	@Override
	public ChatClient.ChatClientRequestSpec toolCallbacks(ToolCallback... toolCallbacks) {
		delegate.toolCallbacks(toolCallbacks);
		return this;
	}

	@Override
	public ChatClient.ChatClientRequestSpec toolCallbacks(List<ToolCallback> toolCallbacks) {
		delegate.toolCallbacks(toolCallbacks);
		return this;
	}

	@Override
	public ChatClient.ChatClientRequestSpec toolCallbacks(ToolCallbackProvider... toolCallbackProviders) {
		delegate.toolCallbacks(toolCallbackProviders);
		return this;
	}

	@Override
	public ChatClient.ChatClientRequestSpec toolContext(Map<String, Object> toolContext) {
		delegate.toolContext(toolContext);
		return this;
	}

	@Override
	public ChatClient.ChatClientRequestSpec system(String text) {
		delegate.system(text);
		return this;
	}

	@Override
	public ChatClient.ChatClientRequestSpec system(Resource textResource, Charset charset) {
		delegate.system(textResource, charset);
		return this;
	}

	@Override
	public ChatClient.ChatClientRequestSpec system(Resource text) {
		delegate.system(text);
		return this;
	}

	@Override
	public ChatClient.ChatClientRequestSpec system(Consumer<ChatClient.PromptSystemSpec> consumer) {
		delegate.system(consumer);
		return this;
	}

	@Override
	public ChatClient.ChatClientRequestSpec user(String text) {
		delegate.user(text);
		return this;
	}

	@Override
	public ChatClient.ChatClientRequestSpec user(Resource text, Charset charset) {
		delegate.user(text, charset);
		return this;
	}

	@Override
	public ChatClient.ChatClientRequestSpec user(Resource text) {
		delegate.user(text);
		return this;
	}

	@Override
	public ChatClient.ChatClientRequestSpec user(Consumer<ChatClient.PromptUserSpec> consumer) {
		delegate.user(consumer);
		return this;
	}

	@Override
	public ChatClient.ChatClientRequestSpec templateRenderer(TemplateRenderer templateRenderer) {
		delegate.templateRenderer(templateRenderer);
		return this;
	}

	// ---------- 核心 ----------

	@Override
	public ChatClient.CallResponseSpec call() {
		return new InvocationAwareCallResponseSpec(delegate.call(), userProvider, robotProvider, resolver);
	}

	@Override
	public ChatClient.StreamResponseSpec stream() {
		return new InvocationAwareStreamResponseSpec(delegate.stream(), userProvider, robotProvider, resolver);
	}

	@Override
	public ChatClient.Builder mutate() {
		return delegate.mutate();
	}

}
