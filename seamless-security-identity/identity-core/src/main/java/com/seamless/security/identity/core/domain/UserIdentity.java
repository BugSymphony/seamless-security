package com.seamless.security.identity.core.domain;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;

import com.seamless.security.identity.api.Authority;
import com.seamless.security.identity.api.Identity;
import com.seamless.security.identity.api.IdentityType;

/**
 * 用户运行时身份模型
 *
 * @author William Qin
 */
public record UserIdentity(

		/**
		 * 用户唯一标识
		 */
		String id,

		/**
		 * 用户显示名称
		 */
		String name,

		/**
		 * 用户拥有的权限集合
		 */
		Collection<? extends Authority> authorities,

		/**
		 * 扩展属性集合
		 */
		Map<String, Object> attributes

) implements Identity {

	public UserIdentity {
		Objects.requireNonNull(id, "id cannot be null");

		authorities = authorities == null ? Collections.emptyList() : Collections.unmodifiableCollection(authorities);

		attributes = attributes == null ? Collections.emptyMap() : Collections.unmodifiableMap(attributes);
	}

	/**
	 * 用户身份类型固定为 USER。
	 */
	@Override
	public IdentityType type() {
		return IdentityType.USER;
	}

}