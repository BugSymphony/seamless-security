package com.seamless.security.identity.auth.authentication.handler;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.util.Assert;

import com.seamless.security.identity.auth.domain.dto.LogoutRequest;
import com.seamless.security.identity.auth.service.auth.AuthenticationService;
import com.seamless.security.identity.auth.support.utils.RequestUtils;

/**
 * @author William Qin
 */
public class UserLogoutHandler implements LogoutHandler, InitializingBean {

	private final Logger logger = LoggerFactory.getLogger(UserLogoutHandler.class);

	private AuthenticationService authenticationService;

	public UserLogoutHandler(AuthenticationService authenticationService) {
		this.authenticationService = authenticationService;
	}

	@Override
	public void afterPropertiesSet() throws Exception {
		Assert.notNull(this.authenticationService, "A AuthenticationService must be set");
	}

	@Override
	public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
		LogoutRequest logoutRequest = RequestUtils.getRequestBody(request, LogoutRequest.class, true);
		authenticationService.logout(logoutRequest);
	}

}
