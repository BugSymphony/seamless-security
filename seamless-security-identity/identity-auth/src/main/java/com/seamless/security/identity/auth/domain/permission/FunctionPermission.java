package com.seamless.security.identity.auth.domain.permission;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import com.seamless.security.identity.auth.support.constants.SecurityConstants;

/**
 * 功能权限
 *
 * @author William Qin
 **/
@Getter
@Setter
@ToString(callSuper = true)
public class FunctionPermission extends Permission {

	private static final long serialVersionUID = -2971701499200582343L;

	public FunctionPermission(String code, String name) {
		super(code, name);
	}

	@Override
	protected String getAuthorityPrefix() {
		return SecurityConstants.AUTHORITY_PERMISSION_FUNC_PREFIX;
	}

	public static Builder builder() {
		return new Builder();
	}

	public static class Builder extends PermissionBuilder<Builder> {

		@Override
		public Permission build() {
			return new FunctionPermission(code, name);
		}

	}

}
