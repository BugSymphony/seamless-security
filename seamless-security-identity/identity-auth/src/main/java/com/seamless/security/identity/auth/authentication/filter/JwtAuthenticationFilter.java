package com.seamless.security.identity.auth.authentication.filter;

import java.io.IOException;
import java.util.Optional;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationDetailsSource;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.AuthenticationConverter;
import org.springframework.security.web.authentication.AuthenticationEntryPointFailureHandler;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.security.web.context.RequestAttributeSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestHeaderRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.util.CollectionUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import com.seamless.security.identity.auth.authentication.handler.FailureAuthenticationEntryPoint;
import com.seamless.security.identity.auth.config.AuthenticationProperties;
import com.seamless.security.identity.auth.context.SeamlessRequestContext;
import com.seamless.security.identity.auth.domain.event.JwtAuthSuccessEvent;
import com.seamless.security.identity.auth.authentication.UnifiedAuthentication;
import com.seamless.security.identity.auth.authentication.jwt.JwtAuthenticationConverter;
import com.seamless.security.identity.auth.domain.user.BaseUser;
import com.seamless.security.identity.auth.support.constants.SecurityConstants;

/**
 * JWT认证过滤器
 *
 * @author William Qin
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

	private final AuthenticationProperties authenticationProperties;

	private AuthenticationConverter authenticationConverter = new JwtAuthenticationConverter();

	protected AuthenticationDetailsSource<HttpServletRequest, ?> authenticationDetailsSource = new WebAuthenticationDetailsSource();

	protected ApplicationEventPublisher eventPublisher;

	private AuthenticationManager authenticationManager;

	private RequestMatcher requiresAuthenticationRequestMatcher = new RequestHeaderRequestMatcher(
			SecurityConstants.AUTH_TOKEN_HEADER);

	private RequestMatcher excludedEndpointsRequestMatcher;

	private AuthenticationEntryPoint authenticationEntryPoint = new FailureAuthenticationEntryPoint();

	private AuthenticationFailureHandler authenticationFailureHandler = new AuthenticationEntryPointFailureHandler(
			(request, response, exception) -> this.authenticationEntryPoint.commence(request, response, exception));

	private SecurityContextHolderStrategy securityContextHolderStrategy = SecurityContextHolder
		.getContextHolderStrategy();

	private SecurityContextRepository securityContextRepository = new RequestAttributeSecurityContextRepository();

	public JwtAuthenticationFilter(AuthenticationProperties authenticationProperties,
			AuthenticationManager authenticationManager) {
		this.authenticationProperties = authenticationProperties;
		this.authenticationManager = authenticationManager;
		initExcludedEndpoints();
	}

	public JwtAuthenticationFilter(AuthenticationProperties authenticationProperties) {
		this.authenticationProperties = authenticationProperties;
		initExcludedEndpoints();
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		if (!requiresAuthentication(request, response)) {
			filterChain.doFilter(request, response);
			return;
		}

		Authentication authenticationRequest;
		try {
			authenticationRequest = this.authenticationConverter.convert(request);
		}
		catch (AuthenticationException invalid) {
			logger.trace("Sending to authentication entry point since failed to resolve jwt token", invalid);
			this.authenticationEntryPoint.commence(request, response, invalid);
			return;
		}

		if (authenticationRequest == null) {
			logger.trace("Did not process request since did not find jwt token");
			filterChain.doFilter(request, response);
			return;
		}

		try {
			Authentication authenticationResult = this.authenticationManager.authenticate(authenticationRequest);
			if (authenticationRequest == null) {
				throw new AuthenticationServiceException("Cannot authenticate " + authenticationRequest);
			}
			if (authenticationResult instanceof UnifiedAuthentication unifiedAuthentication) {
				successfulAuthentication(request, response, filterChain, unifiedAuthentication);
			}
			filterChain.doFilter(request, response);
		}
		catch (AuthenticationException failed) {
			this.securityContextHolderStrategy.clearContext();
			logger.trace("Failed to process authentication request", failed);
			this.authenticationFailureHandler.onAuthenticationFailure(request, response, failed);
		}
	}

	protected boolean requiresAuthentication(HttpServletRequest request, HttpServletResponse response) {
		// 匹配排除的请求
		if (this.excludedEndpointsRequestMatcher != null && this.excludedEndpointsRequestMatcher.matches(request)) {
			return false;
		}

		// 匹配Authorization请求头
		if (this.requiresAuthenticationRequestMatcher.matches(request)) {
			return true;
		}
		if (logger.isTraceEnabled()) {
			logger.trace("Did not match request to {}", this.requiresAuthenticationRequestMatcher);
		}
		return false;
	}

	/**
	 * 初始化排除的端点
	 */
	protected void initExcludedEndpoints() {
		excludedEndpointsRequestMatcher = Optional.ofNullable(authenticationProperties)
			.map(AuthenticationProperties::getExcludedEndpoints)
			.filter((endpoints) -> !CollectionUtils.isEmpty(endpoints))
			.map((endpoints) -> endpoints.stream()
				.map((endpoint) -> PathPatternRequestMatcher.withDefaults().matcher(endpoint))
				.toArray(RequestMatcher[]::new))
			.map(OrRequestMatcher::new)
			.orElse(null);
	}

	protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response, FilterChain chain,
			UnifiedAuthentication unifiedAuthentication) throws IOException, ServletException {
		SecurityContext context = this.securityContextHolderStrategy.createEmptyContext();
		context.setAuthentication(unifiedAuthentication);
		this.securityContextHolderStrategy.setContext(context);
		this.securityContextRepository.saveContext(context, request, response);
		if (logger.isDebugEnabled()) {
			logger.debug("Set SecurityContextHolder to %s", unifiedAuthentication);
		}

		// 初始化SeamlessRequestContext
		BaseUser user = unifiedAuthentication.getUser();
		SeamlessRequestContext.init();
		SeamlessRequestContext.current().setUser(user);

		if (this.eventPublisher != null) {
			this.eventPublisher.publishEvent(new JwtAuthSuccessEvent(this, user));
		}
	}

	public void setAuthenticationConverter(AuthenticationConverter authenticationConverter) {
		this.authenticationConverter = authenticationConverter;
	}

	public void setAuthenticationDetailsSource(
			AuthenticationDetailsSource<HttpServletRequest, ?> authenticationDetailsSource) {
		this.authenticationDetailsSource = authenticationDetailsSource;
	}

	public void setAuthenticationManager(AuthenticationManager authenticationManager) {
		this.authenticationManager = authenticationManager;
	}

	public void setRequiresAuthenticationRequestMatcher(RequestMatcher requiresAuthenticationRequestMatcher) {
		this.requiresAuthenticationRequestMatcher = requiresAuthenticationRequestMatcher;
	}

	public void setAuthenticationEntryPoint(AuthenticationEntryPoint authenticationEntryPoint) {
		this.authenticationEntryPoint = authenticationEntryPoint;
	}

	public void setAuthenticationFailureHandler(AuthenticationFailureHandler authenticationFailureHandler) {
		this.authenticationFailureHandler = authenticationFailureHandler;
	}

	public void setSecurityContextHolderStrategy(SecurityContextHolderStrategy securityContextHolderStrategy) {
		this.securityContextHolderStrategy = securityContextHolderStrategy;
	}

	public void setSecurityContextRepository(SecurityContextRepository securityContextRepository) {
		this.securityContextRepository = securityContextRepository;
	}

	public AuthenticationProperties getAuthenticationProperties() {
		return authenticationProperties;
	}

	public void setApplicationEventPublisher(ApplicationEventPublisher eventPublisher) {
		this.eventPublisher = eventPublisher;
	}

}
