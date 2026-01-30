package com.seamless.security.identity.core.support.constants;

import java.util.List;

/**
 * @author William Qin
 **/
public final class SecurityConstants {

	// Authentication
	public static final String AUTH_TOKEN_HEADER = "Authorization";

	public static final String AUTH_TOKEN_TYPE = "Bearer";

	public static final String AUTH_LOGIN_URL = "/api/login";

	public static final String AUTH_LOGOUT_URL = "/api/logout";

	// Granted Authority Prefix
	public static final String AUTHORITY_ROLE_PREFIX = "ROLE_";

	public static final String AUTHORITY_PERMISSION_PREFIX = "PERM_";

	public static final String AUTHORITY_PERMISSION_FUNC_PREFIX = AUTHORITY_PERMISSION_PREFIX + "FUNC_";

	public static final String AUTHORITY_PERMISSION_MENU_PREFIX = AUTHORITY_PERMISSION_PREFIX + "MENU_";

	public static final String AUTHORITY_PERMISSION_DATA_PREFIX = AUTHORITY_PERMISSION_PREFIX + "DATA_";

	public static final List<String> AUTHORITY_ILLEGAL_PREFIX = List.of(AUTHORITY_ROLE_PREFIX,
			AUTHORITY_PERMISSION_PREFIX, AUTHORITY_PERMISSION_FUNC_PREFIX, AUTHORITY_PERMISSION_MENU_PREFIX,
			AUTHORITY_PERMISSION_DATA_PREFIX);

	public static final String AUTH_ERROR_I18N_RESOURCE_LOCATION = "classpath:i18n/seamless/identity/core/messages";

	// Cache Names
	public static final String BLACK_TOKEN_CACHE_NAME = "blackTokenCache";

	// Evaluation Policy Keys
	public static final String EVALUATION_POLICY_KEY_SUBJECT = "subject";

	public static final String EVALUATION_POLICY_KEY_RESOURCE = "resource";

	public static final String EVALUATION_POLICY_KEY_ENVIRONMENT = "environment";

	public static final String DEFAULT_CHARSET = "UTF-8";

	private SecurityConstants() {
	}

}
