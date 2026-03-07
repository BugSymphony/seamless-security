package com.seamless.security.identity.auth.authentication.jwt;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationConverter;
import org.springframework.util.StringUtils;

import com.seamless.security.identity.auth.support.constants.SecurityConstants;
import com.seamless.security.identity.auth.support.exception.JwtTokenInvalidException;
import com.seamless.security.identity.auth.support.exception.SecurityErrorCode;

/**
 * @author William Qin
 */
public class JwtAuthenticationConverter implements AuthenticationConverter {

	private static final int OFFSET = SecurityConstants.AUTH_TOKEN_TYPE.length() + 1;

	@Override
	public Authentication convert(HttpServletRequest request) {
		String token = request.getHeader(SecurityConstants.AUTH_TOKEN_HEADER);
		if (StringUtils.hasText(token) && token.startsWith(SecurityConstants.AUTH_TOKEN_TYPE)) {
			token = token.substring(OFFSET);
			return new JwtAuthenticationToken(token);
		}
		throw new JwtTokenInvalidException(SecurityErrorCode.JWT_TOKEN_INVALID.getMessage());
	}

}
