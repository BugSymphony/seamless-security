package com.seamless.security.identity.auth.config.configurers;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.web.HttpSecurityBuilder;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import com.seamless.security.identity.auth.authentication.filter.UserLoginAuthenticationFilter;

/**
 * @author William Qin
 */
public class UserLoginAuthenticationConfigurer<H extends HttpSecurityBuilder<H>>
		extends AbstractHttpConfigurer<UserLoginAuthenticationConfigurer<H>, H> {

	private UserLoginAuthenticationFilter authenticationFilter;

	private AuthenticationEntryPoint failAuthenticationEntryPoint;

	private AuthenticationSuccessHandler successHandler;

	private AuthenticationFailureHandler failureHandler;

	private String loginUrl;

	public UserLoginAuthenticationConfigurer() {
		this.authenticationFilter = new UserLoginAuthenticationFilter();
	}

	@Override
	public void configure(H http) throws Exception {
		authenticationFilter.setAuthenticationManager(http.getSharedObject(AuthenticationManager.class));
		Assert.notNull(successHandler, "successHandler is required");
		authenticationFilter.setAuthenticationSuccessHandler(successHandler);
		if (failAuthenticationEntryPoint != null) {
			authenticationFilter.setAuthenticationEntryPoint(failAuthenticationEntryPoint);
		}
		if (failureHandler != null) {
			authenticationFilter.setAuthenticationFailureHandler(failureHandler);
		}
		if (StringUtils.hasText(loginUrl)) {
			authenticationFilter.setFilterProcessesUrl(loginUrl);
		}
		UserLoginAuthenticationFilter loginFilter = postProcess(authenticationFilter);
		http.addFilterBefore(loginFilter, UsernamePasswordAuthenticationFilter.class);
	}

	/**
	 * 必填项
	 * @param successHandler 登录成功处理器
	 */
	public void successHandler(AuthenticationSuccessHandler successHandler) {
		this.successHandler = successHandler;
	}

	public void failureHandler(AuthenticationFailureHandler failureHandler) {
		this.failureHandler = failureHandler;
	}

	public void loginUrl(String loginUrl) {
		this.loginUrl = loginUrl;
	}

	public void failAuthenticationEntryPoint(AuthenticationEntryPoint failAuthenticationEntryPoint) {
		this.failAuthenticationEntryPoint = failAuthenticationEntryPoint;
	}

}
