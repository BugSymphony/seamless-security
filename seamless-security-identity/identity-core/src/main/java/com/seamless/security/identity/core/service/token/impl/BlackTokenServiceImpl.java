package com.seamless.security.identity.core.service.token.impl;

import java.util.concurrent.TimeUnit;

import com.seamless.security.identity.core.cache.EnhancedCache;
import com.seamless.security.identity.core.cache.EnhancedCacheManager;
import com.seamless.security.identity.core.domain.dto.LogoutRequest;
import com.seamless.security.identity.core.service.token.BlackTokenService;
import com.seamless.security.identity.core.support.constants.SecurityConstants;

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
