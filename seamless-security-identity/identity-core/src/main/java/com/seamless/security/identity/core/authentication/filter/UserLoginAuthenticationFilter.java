package com.seamless.security.identity.core.authentication.filter;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;
import org.springframework.security.web.authentication.AuthenticationConverter;
import org.springframework.security.web.authentication.AuthenticationEntryPointFailureHandler;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

import com.seamless.security.identity.core.authentication.handler.FailureAuthenticationEntryPoint;
import com.seamless.security.identity.core.domain.dto.LoginRequest;
import com.seamless.security.identity.core.support.constants.SecurityConstants;
import com.seamless.security.identity.core.support.exception.IllegalArgumentAuthenticationException;
import com.seamless.security.identity.core.support.exception.SecurityErrorCode;
import com.seamless.security.identity.core.support.utils.RequestUtils;

/**
 * 用户登录认证过滤器
 *
 * @author William Qin
 **/
public class UserLoginAuthenticationFilter extends AbstractAuthenticationProcessingFilter {

	private static final Logger logger = LoggerFactory.getLogger(UserLoginAuthenticationFilter.class);

	private static final RequestMatcher DEFAULT_ANT_PATH_REQUEST_MATCHER = PathPatternRequestMatcher.withDefaults()
		.matcher(HttpMethod.POST, SecurityConstants.AUTH_LOGIN_URL);

	private AuthenticationEntryPoint authenticationEntryPoint = new FailureAuthenticationEntryPoint();

	{
		setAuthenticationConverter(new DefaultUserLoginAuthenticationConverter());
		setAuthenticationFailureHandler(new AuthenticationEntryPointFailureHandler((request, response,
				exception) -> this.authenticationEntryPoint.commence(request, response, exception)));
	}

	public UserLoginAuthenticationFilter() {
		super(DEFAULT_ANT_PATH_REQUEST_MATCHER);
	}

	public UserLoginAuthenticationFilter(AuthenticationManager authenticationManager) {
		super(DEFAULT_ANT_PATH_REQUEST_MATCHER, authenticationManager);
	}

	public void setAuthenticationEntryPoint(AuthenticationEntryPoint authenticationEntryPoint) {
		this.authenticationEntryPoint = authenticationEntryPoint;
	}

	private static final class DefaultUserLoginAuthenticationConverter implements AuthenticationConverter {

		@Override
		public Authentication convert(HttpServletRequest request) {
			LoginRequest loginUser = RequestUtils.getRequestBody(request, LoginRequest.class, true);
			String username = loginUser.getUsername();
			String password = loginUser.getPassword();
			username = (username != null) ? username.trim() : "";
			if (username.isEmpty() || password == null) {
				String message = SecurityErrorCode.USERNAME_OR_PASSWORD_EMPTY.getMessage();
				if (logger.isDebugEnabled()) {
					logger.error(message);
				}
				throw new IllegalArgumentAuthenticationException(message);
			}

			UsernamePasswordAuthenticationToken authToken = UsernamePasswordAuthenticationToken
				.unauthenticated(username, password);
			return authToken;
		}

	}

}
