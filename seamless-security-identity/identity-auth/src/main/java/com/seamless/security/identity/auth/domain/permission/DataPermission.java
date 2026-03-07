package com.seamless.security.identity.auth.domain.permission;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import com.seamless.security.identity.auth.support.constants.SecurityConstants;

/**
 * 数据权限
 *
 * @author William Qin
 **/
@Getter
@Setter
@ToString(callSuper = true)
public class DataPermission extends Permission {

	private static final long serialVersionUID = -7901674366124732659L;

	private String policy;

	public DataPermission(String code, String name, String policy) {
		super(code, name);
		this.policy = policy;
	}

	@Override
	protected String getAuthorityPrefix() {
		return SecurityConstants.AUTHORITY_PERMISSION_DATA_PREFIX;
	}

	public static Builder builder() {
		return new Builder();
	}

	public static class Builder extends PermissionBuilder<Builder> {

		private String policy;

		public Builder policy(String policy) {
			this.policy = policy;
			return this;
		}

		@Override
		public DataPermission build() {
			return new DataPermission(code, name, policy);
		}

	}

}
