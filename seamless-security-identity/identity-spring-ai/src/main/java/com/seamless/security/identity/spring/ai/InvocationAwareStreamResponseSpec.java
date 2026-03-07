package com.seamless.security.identity.spring.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.model.ChatResponse;
import reactor.core.publisher.Flux;

import com.seamless.security.identity.api.IdentityProvider;
import com.seamless.security.identity.api.AuthorizationResolver;
import com.seamless.security.identity.api.Authority;
import com.seamless.security.identity.api.Identity;

/**
 * @author William Qin
 **/
public class InvocationAwareStreamResponseSpec implements ChatClient.StreamResponseSpec {

	private final ChatClient.StreamResponseSpec delegate;

	private final IdentityProvider<Identity> userProvider;

	private final IdentityProvider<Identity> robotProvider;

	private final AuthorizationResolver<Identity, Identity, Authority> resolver;

	public InvocationAwareStreamResponseSpec(ChatClient.StreamResponseSpec delegate,
			IdentityProvider<Identity> userProvider, IdentityProvider<Identity> robotProvider,
			AuthorizationResolver<Identity, Identity, Authority> resolver) {
		this.delegate = delegate;
		this.userProvider = userProvider;
		this.robotProvider = robotProvider;
		this.resolver = resolver;
	}

	@Override
	public Flux<ChatClientResponse> chatClientResponse() {
		return delegate.chatClientResponse();
	}

	@Override
	public Flux<ChatResponse> chatResponse() {
		return delegate.chatResponse();
	}

	@Override
	public Flux<String> content() {
		return delegate.content();
	}

}
