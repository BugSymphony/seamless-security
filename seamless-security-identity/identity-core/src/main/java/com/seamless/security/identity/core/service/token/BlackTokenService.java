package com.seamless.security.identity.core.service.token;

import com.seamless.security.identity.core.domain.dto.LogoutRequest;

/**
 * 令牌黑名单服务
 *
 * @author William Qin
 **/
public interface BlackTokenService {

	/**
	 * 登出标记
	 * @param logoutRequest 登出请求
	 */
	void markLogoutEvent(LogoutRequest logoutRequest);

	/**
	 * 是否登出
	 * @param token 令牌
	 * @return 是否登出
	 */
	boolean isLogout(String token);

}
