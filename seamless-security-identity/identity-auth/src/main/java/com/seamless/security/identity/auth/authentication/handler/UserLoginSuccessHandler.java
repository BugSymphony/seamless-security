package com.seamless.security.identity.auth.authentication.handler;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.util.Assert;

import com.seamless.security.identity.auth.domain.dto.LoginResponse;
import com.seamless.security.identity.auth.service.auth.AuthenticationService;
import com.seamless.security.identity.auth.support.utils.ResponseUtils;

/**
 * @author William Qin
 **/
public class UserLoginSuccessHandler implements AuthenticationSuccessHandler {

	private final AuthenticationService authenticatorService;

	public UserLoginSuccessHandler(AuthenticationService authenticatorService) {
		this.authenticatorService = authenticatorService;
	}

	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) throws IOException, ServletException {
		Assert.isInstanceOf(UsernamePasswordAuthenticationToken.class, authentication);
		UsernamePasswordAuthenticationToken authToken = (UsernamePasswordAuthenticationToken) authentication;
		LoginResponse loginResponse = authenticatorService.onLoginSuccess(authToken);
		ResponseUtils.writeJsonResponse(response, loginResponse);
	}

}
