package com.seamless.security.identity.auth.service.token.impl;

import java.util.concurrent.TimeUnit;

import com.seamless.security.identity.auth.domain.dto.LogoutRequest;
import com.seamless.security.identity.auth.cache.EnhancedCache;
import com.seamless.security.identity.auth.cache.EnhancedCacheManager;
import com.seamless.security.identity.auth.service.token.BlackTokenService;
import com.seamless.security.identity.auth.support.constants.SecurityConstants;

/**
 * @author William Qin
 **/
public class BlackTokenServiceImpl implements BlackTokenService {

	private final EnhancedCache cache;

	public BlackTokenServiceImpl(EnhancedCacheManager cacheManager) {
		cache = cacheManager.getEnhancedCache(SecurityConstants.BLACK_TOKEN_CACHE_NAME);
	}

	@Override
	public void markLogoutEvent(LogoutRequest logoutRequest) {
		cache.putWithTTL(logoutRequest.getToken(), logoutRequest, logoutRequest.getLogoutTime().getTime(),
				TimeUnit.MILLISECONDS);
	}

	@Override
	public boolean isLogout(String token) {
		return cache.exists(token);
	}

}
