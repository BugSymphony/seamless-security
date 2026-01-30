package com.seamless.security.identity.core.domain.permission;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import com.seamless.security.identity.core.support.constants.SecurityConstants;

/**
 * 菜单权限
 *
 * @author William Qin
 **/
@Getter
@Setter
@ToString(callSuper = true)
public class MenuPermission extends Permission {

	private static final long serialVersionUID = -7560187050639812960L;

	public MenuPermission(String code, String name) {
		super(code, name);
	}

	@Override
	protected String getAuthorityPrefix() {
		return SecurityConstants.AUTHORITY_PERMISSION_MENU_PREFIX;
	}

	public static Builder builder() {
		return new Builder();
	}

	public static class Builder extends PermissionBuilder<Builder> {

		@Override
		public MenuPermission build() {
			return new MenuPermission(code, name);
		}

	}

}
