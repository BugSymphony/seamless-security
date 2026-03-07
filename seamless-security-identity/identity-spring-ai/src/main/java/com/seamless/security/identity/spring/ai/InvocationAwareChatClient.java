package com.seamless.security.identity.spring.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;

import com.seamless.security.identity.api.IdentityProvider;
import com.seamless.security.identity.api.AuthorizationResolver;
import com.seamless.security.identity.api.Authority;
import com.seamless.security.identity.api.Identity;

/**
 * @author William Qin
 **/
public class InvocationAwareChatClient implements ChatClient {

	private final ChatClient delegate;

	private final IdentityProvider<Identity> userProvider;

	private final IdentityProvider<Identity> robotProvider;

	private final AuthorizationResolver<Identity, Identity, Authority> resolver;

	public InvocationAwareChatClient(ChatClient delegate, IdentityProvider<Identity> userProvider,
			IdentityProvider<Identity> robotProvider, AuthorizationResolver<Identity, Identity, Authority> resolver) {

		this.delegate = delegate;
		this.userProvider = userProvider;
		this.robotProvider = robotProvider;
		this.resolver = resolver;
	}

	@Override
	public ChatClientRequestSpec prompt() {
		return wrap(delegate.prompt());
	}

	@Override
	public ChatClientRequestSpec prompt(String content) {
		return wrap(delegate.prompt(content));
	}

	@Override
	public ChatClientRequestSpec prompt(Prompt prompt) {
		return wrap(delegate.prompt(prompt));
	}

	@Override
	public Builder mutate() {
		return delegate.mutate();
	}

	private ChatClientRequestSpec wrap(ChatClientRequestSpec spec) {
		return new InvocationAwareChatClientRequestSpec(spec, userProvider, robotProvider, resolver);
	}

	public static InvocationAwareChatClientBuilder builder(ChatClient.Builder delegate) {
		return new InvocationAwareChatClientBuilder(delegate);
	}

}
