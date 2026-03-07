package com.seamless.security.identity.auth.service.auth;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import com.seamless.security.identity.auth.domain.dto.LoginRequest;
import com.seamless.security.identity.auth.domain.dto.LoginResponse;
import com.seamless.security.identity.auth.domain.dto.LogoutRequest;
import com.seamless.security.identity.auth.domain.user.BaseUser;

/**
 * 认证服务
 *
 * @author William Qin
 **/
public interface AuthenticationService {

	/**
	 * 用户密码认证
	 * @param loginUser 登录用户信息
	 * @return 登录成功信息
	 */
	LoginResponse login(LoginRequest loginUser);

	/**
	 * 用户密码认证成功
	 * @param authentication 认证信息 认证信息中包含用户信息
	 * @return 登录成功信息
	 */
	LoginResponse onLoginSuccess(UsernamePasswordAuthenticationToken authentication);

	/**
	 * 登出
	 */
	void logout(LogoutRequest request);

	/**
	 * 刷新令牌
	 * @param refreshToken 刷新令牌
	 * @return 登录成功信息
	 */
	LoginResponse refreshToken(String refreshToken);

	/**
	 * 获取用户
	 * @param isBot 机器人
	 * @param username 用户名
	 * @param throwIfNotFound 是否抛出用户未找到异常
	 * @return 用户
	 */
	<U extends BaseUser> U fetchUser(boolean isBot, String username, boolean throwIfNotFound);

}
