package com.seamless.security.identity.core.authentication.handler;

import java.io.IOException;
import java.util.Optional;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

import com.seamless.security.identity.core.domain.dto.UnifiedErrorObject;
import com.seamless.security.identity.core.support.exception.IllegalArgumentAuthenticationException;
import com.seamless.security.identity.core.support.utils.JsonUtils;

/**
 * 认证失败处理
 *
 * @author William Qin
 **/
public class FailureAuthenticationEntryPoint implements AuthenticationEntryPoint {

	private static final Logger logger = LoggerFactory.getLogger(FailureAuthenticationEntryPoint.class);

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException authException) throws IOException, ServletException {
		logger.debug("Authenticated entry point called. Authentication failed");
		int status = HttpStatus.UNAUTHORIZED.value();
		String message = Optional.ofNullable(authException.getMessage()).orElse("Authentication failed");
		if (authException instanceof IllegalArgumentAuthenticationException) {
			status = HttpStatus.BAD_REQUEST.value();
		}
		UnifiedErrorObject error = UnifiedErrorObject.builder()
			.status(status)
			.error(authException.getClass().getName())
			.message(message)
			.build();

		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setCharacterEncoding("UTF-8");
		response.setStatus(status);
		response.getWriter().write(JsonUtils.toJson(error));
		response.getWriter().flush();
	}

}
