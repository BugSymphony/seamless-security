package com.seamless.security.identity.auth.support.exception;

import org.springframework.context.support.ReloadableResourceBundleMessageSource;

import com.seamless.security.identity.auth.support.utils.I18nUtil;
import com.seamless.security.identity.auth.support.constants.SecurityConstants;

/**
 * 认证错误码
 *
 * @author William Qin
 **/
public enum SecurityErrorCode implements ErrorCode {

	REQUEST_USER_EMPTY("请求用户为空"), USERNAME_OR_PASSWORD_EMPTY("用户名或密码为空"), REFRESH_TOKEN_EXPIRED("刷新令牌过期。请重新登录!"),
	REFRESH_TOKEN_INVALID("刷新令牌无效"), USER_NOT_FOUND("用户不存在"), USER_NOT_STANDARD_USER("用户不是标准用户"),
	USER_TYPE_NOT_FOUND("用户类型不存在"), JWT_TOKEN_INVALID("JWT token无效"), JWT_UNKNOWN_TOKEN_TYPE("未知令牌类型"),
	JWT_TOKEN_LOGOUT("令牌已登出"), JWT_TOKEN_NO_BOT_ACCESS_TOKEN("机器人无访问令牌"),;

	private static final ReloadableResourceBundleMessageSource MESSAGE_SOURCE = I18nUtil
		.createMessageSource(SecurityConstants.AUTH_ERROR_I18N_RESOURCE_LOCATION);

	private final String defaultMessage;

	private final int responseCode;

	SecurityErrorCode(String defaultMessage) {
		this.defaultMessage = defaultMessage;
		this.responseCode = 500;
	}

	SecurityErrorCode(String defaultMessage, int responseCode) {
		this.defaultMessage = defaultMessage;
		this.responseCode = responseCode;
	}

	@Override
	public String defaultMessage() {
		return defaultMessage;
	}

	@Override
	public int getResponseCode() {
		return responseCode;
	}

	@Override
	public String getMessage(Object... params) {
		return I18nUtil.getMessage(MESSAGE_SOURCE, this, params);
	}

}
