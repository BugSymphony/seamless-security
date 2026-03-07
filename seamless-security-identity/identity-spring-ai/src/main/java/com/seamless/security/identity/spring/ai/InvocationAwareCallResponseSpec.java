package com.seamless.security.identity.spring.ai;

import java.util.function.Supplier;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.ResponseEntity;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.converter.StructuredOutputConverter;
import org.springframework.core.ParameterizedTypeReference;

import com.seamless.security.identity.api.IdentityProvider;
import com.seamless.security.identity.api.AuthorizationResolver;
import com.seamless.security.identity.api.Authority;
import com.seamless.security.identity.api.Identity;
import com.seamless.security.identity.core.invocation.InvocationScope;

/**
 * @author William Qin
 **/
public class InvocationAwareCallResponseSpec implements ChatClient.CallResponseSpec {

	private final ChatClient.CallResponseSpec delegate;

	private final IdentityProvider<Identity> userProvider;

	private final IdentityProvider<Identity> robotProvider;

	private final AuthorizationResolver<Identity, Identity, Authority> resolver;

	public InvocationAwareCallResponseSpec(ChatClient.CallResponseSpec delegate,
			IdentityProvider<Identity> userProvider, IdentityProvider<Identity> robotProvider,
			AuthorizationResolver<Identity, Identity, Authority> resolver) {
		this.delegate = delegate;
		this.userProvider = userProvider;
		this.robotProvider = robotProvider;
		this.resolver = resolver;
	}

	@Override
	public <T> T entity(ParameterizedTypeReference<T> type) {
		return withContext(() -> delegate.entity(type));
	}

	@Override
	public <T> T entity(StructuredOutputConverter<T> structuredOutputConverter) {
		return withContext(() -> delegate.entity(structuredOutputConverter));
	}

	@Override
	public <T> T entity(Class<T> type) {
		return withContext(() -> delegate.entity(type));
	}

	@Override
	public ChatClientResponse chatClientResponse() {
		return withContext(() -> delegate.chatClientResponse());
	}

	@Override
	public ChatResponse chatResponse() {
		return withContext(() -> delegate.chatResponse());
	}

	@Override
	public String content() {
		return withContext(() -> delegate.content());
	}

	@Override
	public <T> ResponseEntity<ChatResponse, T> responseEntity(Class<T> type) {
		return withContext(() -> delegate.responseEntity(type));
	}

	@Override
	public <T> ResponseEntity<ChatResponse, T> responseEntity(ParameterizedTypeReference<T> type) {
		return withContext(() -> delegate.responseEntity(type));
	}

	@Override
	public <T> ResponseEntity<ChatResponse, T> responseEntity(StructuredOutputConverter<T> structuredOutputConverter) {
		return withContext(() -> delegate.responseEntity(structuredOutputConverter));
	}

	private <R> R withContext(Supplier<R> action) {
		return InvocationScope.spec()
			.as(userProvider == null ? null : userProvider.get())
			.delegate(robotProvider == null ? null : robotProvider.get())
			.using(resolver)
			.call(action);
	}

}
