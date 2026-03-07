package com.seamless.security.identity.auth.authentication.jwt;

import com.auth0.jwt.exceptions.JWTVerificationException;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.security.authentication.AccountStatusUserDetailsChecker;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetailsChecker;
import org.springframework.util.Assert;

import com.seamless.security.identity.auth.config.AuthenticationProperties;
import com.seamless.security.identity.auth.domain.token.JwtTokenClaims;
import com.seamless.security.identity.auth.domain.token.JwtTokenCredential;
import com.seamless.security.identity.auth.domain.user.BotUser;
import com.seamless.security.identity.auth.domain.user.StandardUser;
import com.seamless.security.identity.auth.service.auth.AuthenticationService;
import com.seamless.security.identity.auth.service.token.BlackTokenService;
import com.seamless.security.identity.auth.service.token.JwtService;
import com.seamless.security.identity.auth.support.enums.AccessTokenType;
import com.seamless.security.identity.auth.support.exception.IllegalArgumentAuthenticationException;
import com.seamless.security.identity.auth.support.exception.JwtTokenInvalidException;
import com.seamless.security.identity.auth.support.exception.SecurityErrorCode;
import com.seamless.security.identity.auth.authentication.UnifiedAuthentication;
import com.seamless.security.identity.auth.domain.user.BaseUser;

/**
 * JWT认证提供者
 *
 * @author William Qin
 */
public class JwtAuthenticationProvider implements AuthenticationProvider, InitializingBean {

	/**
	 * 用户状态检查器
	 */
	private UserDetailsChecker userDetailsChecker = new AccountStatusUserDetailsChecker();

	/**
	 * JWT令牌解码器
	 */
	private JwtService<BaseUser> jwtCodec;

	private AuthenticationService authenticationService;

	/**
	 * 认证配置
	 */
	private AuthenticationProperties authenticationProperties;

	private BlackTokenService blackTokenService;

	public JwtAuthenticationProvider(AuthenticationProperties authenticationProperties,
			AuthenticationService authenticationService, BlackTokenService blackTokenService,
			JwtService<BaseUser> jwtCodec) {
		this.authenticationProperties = authenticationProperties;
		this.authenticationService = authenticationService;
		this.blackTokenService = blackTokenService;
		this.jwtCodec = jwtCodec;
	}

	@Override
	public void afterPropertiesSet() throws Exception {
		Assert.notNull(userDetailsChecker, "A authentication checks must be set");
		Assert.notNull(jwtCodec, "A jwtCodec must be set");
		Assert.notNull(authenticationService, "A authenticationService must be set");
	}

	/**
	 * 认证
	 * <p>
	 * 登录认证令牌、个人访问令牌、机器人访问令牌
	 * </p>
	 * @param authentication 认证信息
	 * @return 认证信息
	 * @throws AuthenticationException 认证异常
	 */
	@Override
	public Authentication authenticate(Authentication authentication) throws AuthenticationException {
		JwtAuthenticationToken authenticationToken = (JwtAuthenticationToken) authentication;
		String token = authenticationToken.getToken();
		JwtTokenClaims tokenClaims;
		try {
			// 验证令牌合法性并获取用户信息
			tokenClaims = jwtCodec.validateAndDecode(token);
		}
		catch (JWTVerificationException ex) {
			throw new JwtTokenInvalidException(SecurityErrorCode.JWT_TOKEN_INVALID.getMessage());
		}

		// 验证访问令牌
		validateAccessToken(token, tokenClaims);

		BaseUser user = tokenClaims.getUser();
		// 获取最新用户状态
		boolean fetchLatestUserStatus = authenticationProperties.isFetchLatestUserStatus()
				|| !authenticationProperties.getJwt().isIncludeGrantedAuthority();
		if (fetchLatestUserStatus) {
			user = authenticationService.fetchUser(AccessTokenType.BOT_TOKEN == tokenClaims.getType(),
					user.getUsername(), true);
		}

		// 账户状态检查
		userDetailsChecker.check(user);

		// 补充用户信息
		populateUserInfo(user);

		return UnifiedAuthentication.authenticated(user, user.getAuthorities());
	}

	/**
	 * 填充用户信息
	 * @param user 用户
	 */
	protected void populateUserInfo(BaseUser user) {

	}

	/**
	 * 验证令牌
	 * @param token 令牌
	 * @param tokenClaims 令牌信息
	 */
	protected void validateAccessToken(String token, JwtTokenClaims tokenClaims) {
		// 令牌是否登出
		if (blackTokenService.isLogout(token)) {
			throw new JwtTokenInvalidException(SecurityErrorCode.JWT_TOKEN_LOGOUT.getMessage());
		}

		// 校验当前用户是否还拥有此令牌或其它验证
		BaseUser user = tokenClaims.getUser();
		switch (tokenClaims.getType()) {
			case LOGIN_TOKEN -> validateLoginToken(token, (StandardUser) user);
			case BOT_TOKEN -> validateBotToken(token, (BotUser) user);
			case PERSONAL_ACCESS_TOKEN -> validatePersonalAccessToken(token, (StandardUser) user);
			default ->
				throw new IllegalArgumentAuthenticationException(SecurityErrorCode.JWT_UNKNOWN_TOKEN_TYPE.getMessage());
		}
	}

	/**
	 * 验证个人访问令牌
	 * @param token 令牌
	 * @param user 用户
	 */
	protected void validateLoginToken(String token, StandardUser user) {
		// NO-OP
	}

	/**
	 * 验证机器人访问令牌
	 * @param token 令牌
	 * @param user 用户
	 */
	protected void validateBotToken(String token, BotUser user) {
		BotUser botUser = authenticationService.fetchUser(true, user.getUsername(), true);
		JwtTokenCredential credential = botUser.getCredential();
		if (credential == null) {
			throw new JwtTokenInvalidException(SecurityErrorCode.JWT_TOKEN_NO_BOT_ACCESS_TOKEN.getMessage());
		}
		if (!token.equals(credential.getToken())) {
			throw new JwtTokenInvalidException(SecurityErrorCode.JWT_TOKEN_INVALID.getMessage());
		}
	}

	/**
	 * 验证个人访问令牌
	 * @param token 令牌
	 * @param user 用户
	 */
	protected void validatePersonalAccessToken(String token, StandardUser user) {

	}

	/**
	 * 是否支持此认证
	 * @param authentication 认证信息
	 * @return 是否支持此认证
	 */
	@Override
	public boolean supports(Class<?> authentication) {
		return JwtAuthenticationToken.class.isAssignableFrom(authentication);
	}

	/**
	 * 获取用户详情检查器
	 * @return 用户详情检查器
	 */
	public UserDetailsChecker getUserDetailsChecker() {
		return userDetailsChecker;
	}

	/**
	 * 设置用户详情检查器
	 * @param userDetailsChecker 用户详情检查器
	 */
	public void setUserDetailsChecker(UserDetailsChecker userDetailsChecker) {
		this.userDetailsChecker = userDetailsChecker;
	}

	/**
	 * 获取JWT令牌解码器
	 * @return jwt令牌解码器
	 */
	public JwtService<BaseUser> getJwtCodec() {
		return jwtCodec;
	}

	/**
	 * 设置JWT令牌解码器
	 * @param jwtCodec jwt令牌解码器
	 */
	public void setJwtCodec(JwtService<BaseUser> jwtCodec) {
		this.jwtCodec = jwtCodec;
	}

	/**
	 * 获取认证服务
	 * @return 认证服务
	 */
	public AuthenticationService getAuthenticationService() {
		return authenticationService;
	}

	/**
	 * 设置认证服务
	 * @param authenticationService 认证服务
	 */
	public void setAuthenticationService(AuthenticationService authenticationService) {
		this.authenticationService = authenticationService;
	}

}
