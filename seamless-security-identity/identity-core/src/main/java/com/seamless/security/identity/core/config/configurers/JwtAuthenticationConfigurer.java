package com.seamless.security.identity.core.config.configurers;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.web.HttpSecurityBuilder;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.AuthenticationConverter;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.logout.LogoutFilter;
import org.springframework.security.web.util.matcher.RequestMatcher;

import com.seamless.security.identity.core.authentication.filter.JwtAuthenticationFilter;
import com.seamless.security.identity.core.config.AuthenticationProperties;

/**
 * @author William Qin
 */
public class JwtAuthenticationConfigurer<H extends HttpSecurityBuilder<H>>
		extends AbstractHttpConfigurer<JwtAuthenticationConfigurer<H>, H> {

	private final AuthenticationProperties authenticationProperties;

	private JwtAuthenticationFilter authenticationFilter;

	private ApplicationEventPublisher eventPublisher;

	private AuthenticationConverter authenticationConverter;

	private RequestMatcher requiresAuthenticationRequestMatcher;

	private AuthenticationEntryPoint authenticationEntryPoint;

	private AuthenticationFailureHandler authenticationFailureHandler;

	public JwtAuthenticationConfigurer(AuthenticationProperties authenticationProperties) {
		this.authenticationProperties = authenticationProperties;
		this.authenticationFilter = new JwtAuthenticationFilter(authenticationProperties);
	}

	@Override
	public void configure(H http) throws Exception {
		authenticationFilter.setAuthenticationManager(http.getSharedObject(AuthenticationManager.class));
		if (authenticationConverter != null) {
			authenticationFilter.setAuthenticationConverter(authenticationConverter);
		}
		if (requiresAuthenticationRequestMatcher != null) {
			authenticationFilter.setRequiresAuthenticationRequestMatcher(requiresAuthenticationRequestMatcher);
		}
		if (authenticationEntryPoint != null) {
			authenticationFilter.setAuthenticationEntryPoint(authenticationEntryPoint);
		}
		if (authenticationFailureHandler != null) {
			authenticationFilter.setAuthenticationFailureHandler(authenticationFailureHandler);
		}
		if (eventPublisher != null) {
			authenticationFilter.setApplicationEventPublisher(eventPublisher);
		}

		JwtAuthenticationFilter jwtFilter = postProcess(authenticationFilter);
		http.addFilterBefore(jwtFilter, LogoutFilter.class);
	}

	public JwtAuthenticationConfigurer<H> authenticationConverter(AuthenticationConverter authenticationConverter) {
		this.authenticationConverter = authenticationConverter;
		return this;
	}

	public JwtAuthenticationConfigurer<H> requiresAuthenticationRequestMatcher(
			RequestMatcher requiresAuthenticationRequestMatcher) {
		this.requiresAuthenticationRequestMatcher = requiresAuthenticationRequestMatcher;
		return this;
	}

	public JwtAuthenticationConfigurer<H> authenticationEntryPoint(AuthenticationEntryPoint authenticationEntryPoint) {
		this.authenticationEntryPoint = authenticationEntryPoint;
		return this;
	}

	public JwtAuthenticationConfigurer<H> authenticationFailureHandler(
			AuthenticationFailureHandler authenticationFailureHandler) {
		this.authenticationFailureHandler = authenticationFailureHandler;
		return this;
	}

	public JwtAuthenticationConfigurer<H> eventPublisher(ApplicationEventPublisher eventPublisher) {
		this.eventPublisher = eventPublisher;
		return this;
	}

}
