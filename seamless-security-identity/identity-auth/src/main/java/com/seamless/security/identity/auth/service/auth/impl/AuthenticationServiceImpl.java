package com.seamless.security.identity.auth.service.auth.impl;

import java.util.Date;
import java.util.UUID;

import lombok.AllArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.util.StringUtils;

import com.seamless.security.identity.auth.config.AuthenticationProperties;
import com.seamless.security.identity.auth.context.SeamlessRequestContext;
import com.seamless.security.identity.auth.domain.dto.LoginRequest;
import com.seamless.security.identity.auth.domain.dto.LoginResponse;
import com.seamless.security.identity.auth.domain.dto.LogoutRequest;
import com.seamless.security.identity.auth.domain.event.LoginSuccessEvent;
import com.seamless.security.identity.auth.domain.event.LogoutSuccessEvent;
import com.seamless.security.identity.auth.domain.event.RefreshTokenEvent;
import com.seamless.security.identity.auth.domain.token.JwtTokenCredential;
import com.seamless.security.identity.auth.domain.token.RefreshToken;
import com.seamless.security.identity.auth.domain.user.BaseUser;
import com.seamless.security.identity.auth.domain.user.StandardUser;
import com.seamless.security.identity.auth.service.auth.AuthenticationService;
import com.seamless.security.identity.auth.service.auth.BotUserDetailsService;
import com.seamless.security.identity.auth.service.token.BlackTokenService;
import com.seamless.security.identity.auth.service.token.JwtService;
import com.seamless.security.identity.auth.service.token.RefreshTokenService;
import com.seamless.security.identity.auth.support.enums.AccessTokenType;
import com.seamless.security.identity.auth.support.exception.AccountTypeException;
import com.seamless.security.identity.auth.support.exception.IllegalArgumentAuthenticationException;
import com.seamless.security.identity.auth.support.exception.SecurityErrorCode;

/**
 * @author William Qin
 **/
@AllArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

	private final ApplicationEventPublisher eventPublisher;

	private final AuthenticationProperties authenticationProperties;

	private final UserDetailsService userDetailsService;

	private final BotUserDetailsService botUserDetailsService;

	private final JwtService<BaseUser> jwtCodec;

	private final RefreshTokenService refreshTokenService;

	private final BlackTokenService blackTokenService;

	@Override
	public LoginResponse login(LoginRequest loginUser) {
		// 暂时通过com.seamless.auth.core.authentication.login.UserLoginAuthenticationFilter登录认证
		return null;
	}

	@Override
	public LoginResponse onLoginSuccess(UsernamePasswordAuthenticationToken authToken) {
		StandardUser user;
		Object principal = authToken.getPrincipal();
		if (principal instanceof StandardUser u) {
			user = u;
		}
		else if (principal instanceof User u) {
			user = StandardUser.withUsername(u.getUsername()).authorities(u.getAuthorities()).build();
		}
		else {
			throw new IllegalArgumentAuthenticationException(SecurityErrorCode.USER_NOT_FOUND.getMessage());
		}

		// 刷新令牌
		RefreshToken refreshToken = this.createRefreshToken(user.getUsername());

		// JWT访问令牌
		JwtTokenCredential credential = jwtCodec.encode(AccessTokenType.LOGIN_TOKEN, user);

		// 触发登录成功事件
		eventPublisher.publishEvent(new LoginSuccessEvent(this, user, credential));

		return LoginResponse.builder()
			.refreshToken(refreshToken.getToken())
			.accessToken(credential.getToken())
			.issuedAt(credential.getIssuedAt())
			.expiresAt(credential.getExpiresAt())
			.build();
	}

	@Override
	public void logout(LogoutRequest request) {
		StandardUser user = SeamlessRequestContext.current().getUser();
		// 标记登出
		LogoutRequest event = LogoutRequest.builder()
			.token(request.getToken())
			.username(user.getUsername())
			.logoutTime(new Date())
			.build();
		blackTokenService.markLogoutEvent(event);

		// 删除刷新令牌
		if (request.getRefreshToken() != null) {
			refreshTokenService.delete(request.getRefreshToken());
		}

		// 触发登出成功事件
		eventPublisher.publishEvent(new LogoutSuccessEvent(this, user));
	}

	@Override
	public LoginResponse refreshToken(String requestRefreshToken) {
		RefreshToken existToken = refreshTokenService.findRefreshTokenByToken(requestRefreshToken);
		if (existToken == null || !StringUtils.hasText(existToken.getUsername())) {
			throw new BadCredentialsException(SecurityErrorCode.REFRESH_TOKEN_INVALID.getMessage());
		}

		// 获取用户信息
		UserDetails user = userDetailsService.loadUserByUsername(existToken.getUsername());
		if (user != null) {
			throw new UsernameNotFoundException(SecurityErrorCode.USER_NOT_FOUND.getMessage());
		}

		// 必须StandardUser用户才能够登录和刷新令牌
		if (!(user instanceof StandardUser)) {
			// 非标准用户
			throw new AccountTypeException(SecurityErrorCode.USER_NOT_STANDARD_USER.getMessage());
		}

		// 验证并更新刷新令牌
		RefreshToken refreshToken = this.validateAndUpdateRefreshToken(requestRefreshToken);

		// JWT访问令牌
		JwtTokenCredential credential = jwtCodec.encode(AccessTokenType.LOGIN_TOKEN, (StandardUser) user);

		// 触发刷新令牌事件
		eventPublisher.publishEvent(new RefreshTokenEvent(this));

		return LoginResponse.builder()
			.refreshToken(refreshToken.getToken())
			.accessToken(credential.getToken())
			.issuedAt(credential.getIssuedAt())
			.expiresAt(credential.getExpiresAt())
			.build();
	}

	@Override
	public <U extends BaseUser> U fetchUser(boolean isBot, String username, boolean throwIfNotFound) {
		BaseUser user = null;
		if (isBot) {
			user = botUserDetailsService.loadBotByUsername(username);
		}
		else {
			UserDetails u = userDetailsService.loadUserByUsername(username);
			if (u instanceof StandardUser) {
				user = (StandardUser) u;
			}
			else if (u instanceof User) {
				user = StandardUser.withUsername(u.getUsername()).authorities(u.getAuthorities()).build();
			}
		}
		if (throwIfNotFound && user == null) {
			throw new IllegalArgumentAuthenticationException(SecurityErrorCode.USER_NOT_FOUND.getMessage());
		}
		return (U) user;
	}

	/**
	 * 创建刷新令牌
	 * @param username 用户名
	 * @return 刷新令牌
	 */
	protected RefreshToken createRefreshToken(String username) {
		// 创建刷新令牌
		RefreshToken refreshToken = RefreshToken.builder()
			.token(UUID.randomUUID().toString())
			.username(username)
			.expireTime(System.currentTimeMillis() + authenticationProperties.getRefreshTimeout().toMillis())
			.maxRefreshCount(authenticationProperties.getMaxRefreshCount())
			.build();

		// 保存刷新令牌
		return refreshTokenService.save(refreshToken);
	}

	/**
	 * 验证并更新刷新令牌
	 * @param refreshToken 刷新令牌
	 * @return 刷新令牌
	 */
	protected RefreshToken validateAndUpdateRefreshToken(String refreshToken) {
		RefreshToken existRefreshToken = refreshTokenService.findRefreshTokenByToken(refreshToken);
		// 验证刷新令牌合法性
		if (existRefreshToken == null || existRefreshToken.getExpireTime() < System.currentTimeMillis()) {
			throw new BadCredentialsException(SecurityErrorCode.REFRESH_TOKEN_EXPIRED.getMessage());
		}

		// 删除旧刷新令牌
		refreshTokenService.delete(existRefreshToken.getToken());

		// 重新生成刷新令牌
		return createRefreshToken(existRefreshToken.getUsername());
	}

}
