package com.seamless.security.identity.core.domain.permission;

import java.io.Serializable;
import java.util.Objects;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import com.seamless.security.identity.core.support.constants.SecurityConstants;

/**
 * 权限基类
 *
 * @author William Qin
 **/
@Getter
@Setter
@ToString
public abstract class Permission implements GrantedAuthority, Serializable {

	private static final long serialVersionUID = -614723030191810598L;

	protected final String code;

	protected String name;

	public Permission(String code) {
		this(code, code);
	}

	public Permission(String code, String name) {
		Assert.hasText(code, "A permission code cannot be empty.");
		Assert.isTrue(!SecurityConstants.AUTHORITY_ILLEGAL_PREFIX.stream().anyMatch(code::startsWith), () -> {
			return code + " cannot start with " + SecurityConstants.AUTHORITY_ILLEGAL_PREFIX
					+ "(it is automatically added)";
		});
		this.code = code;
		this.name = StringUtils.hasText(name) ? name : code;
	}

	@Override
	public String getAuthority() {
		return getAuthorityPrefix() + code;
	}

	/**
	 * 从GrantedAuthority中获取权限对象
	 * @param authority 权限
	 * @return 权限
	 */
	public static Permission fromAuthority(String authority) {
		Assert.hasText(authority, "A permission authority cannot be empty.");
		if (authority.startsWith(SecurityConstants.AUTHORITY_PERMISSION_FUNC_PREFIX)) {
			return FunctionPermission.builder()
				.code(authority.substring(SecurityConstants.AUTHORITY_PERMISSION_FUNC_PREFIX.length()))
				.build();
		}
		else if (authority.startsWith(SecurityConstants.AUTHORITY_PERMISSION_MENU_PREFIX)) {
			return MenuPermission.builder()
				.code(authority.substring(SecurityConstants.AUTHORITY_PERMISSION_MENU_PREFIX.length()))
				.build();
		}
		else if (authority.startsWith(SecurityConstants.AUTHORITY_PERMISSION_DATA_PREFIX)) {
			return DataPermission.builder()
				.code(authority.substring(SecurityConstants.AUTHORITY_PERMISSION_DATA_PREFIX.length()))
				.build();
		}
		// authority is not a permission
		return null;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		Permission that = (Permission) o;
		return Objects.equals(code, that.code);
	}

	@Override
	public int hashCode() {
		return code.hashCode();
	}

	/**
	 * 权限前缀
	 * @return 权限前缀
	 */
	protected abstract String getAuthorityPrefix();

	public static abstract class PermissionBuilder<T extends PermissionBuilder> {

		protected String code;

		protected String name;

		public T code(String code) {
			this.code = code;
			return (T) this;
		}

		public T name(String name) {
			this.name = name;
			return (T) this;
		}

		public abstract Permission build();

	}

}
